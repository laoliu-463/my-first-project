package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.RedisConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 套餐服务实现类
 * 提供套餐相关的业务逻辑处理，包括新增、修改、删除、查询、启用/禁用等功能
 * 使用Redis缓存套餐数据，提高查询性能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    private SetmealMapper setmealMapper;
    
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    
    @Autowired
    private DishMapper dishMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 根据分类ID查询套餐列表（带缓存）
     * 查询指定分类下的所有套餐，只返回起售状态的套餐
     * 优先从Redis缓存查询，缓存未命中则查询数据库并更新缓存
     *
     * @param categoryId 分类ID
     * @return List<SetmealVO> 套餐列表
     */
    @SuppressWarnings("unchecked")
    public List<SetmealVO> listByCategoryId(Long categoryId) {
        // 构造Redis key
        String key = RedisConstant.SETMEAL_KEY + categoryId;
        
        // 先从Redis查询
        List<SetmealVO> setmealVOList = (List<SetmealVO>) redisTemplate.opsForValue().get(key);
        
        if (setmealVOList != null && !setmealVOList.isEmpty()) {
            log.info("从Redis缓存中获取套餐数据，categoryId: {}", categoryId);
            return setmealVOList;
        }
        
        // 缓存中没有，查询数据库
        log.info("Redis缓存未命中，从数据库查询套餐数据，categoryId: {}", categoryId);
        
        Setmeal setmeal = Setmeal.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE) // 只查询启用的套餐
                .build();
        
        List<Setmeal> setmealList = setmealMapper.list(setmeal);
        
        setmealVOList = new ArrayList<>();
        for (Setmeal s : setmealList) {
            SetmealVO setmealVO = new SetmealVO();
            BeanUtils.copyProperties(s, setmealVO);
            setmealVOList.add(setmealVO);
        }
        
        // 存入Redis缓存
        redisTemplate.opsForValue().set(key, setmealVOList);
        log.info("套餐数据已存入Redis缓存，categoryId: {}, 数量: {}", categoryId, setmealVOList.size());
        
        return setmealVOList;
    }

    /**
     * 根据套餐ID查询套餐详情（含菜品）
     * 查询指定套餐的详细信息，包括套餐基本信息和套餐菜品列表
     *
     * @param id 套餐ID
     * @return SetmealVO 套餐信息，包含套餐和套餐菜品列表，如果不存在返回null
     */
    public SetmealVO getByIdWithDish(Long id) {
        log.info("根据套餐id查询套餐详情，id: {}", id);
        
        // 查询套餐基本信息
        Setmeal setmeal = setmealMapper.getById(id);
        if (setmeal == null) {
            return null;
        }
        
        // 查询套餐菜品关系
        List<SetmealDish> setmealDishes = setmealDishMapper.getBySetmealId(id);
        
        // 封装VO
        SetmealVO setmealVO = new SetmealVO();
        BeanUtils.copyProperties(setmeal, setmealVO);
        setmealVO.setSetmealDishes(setmealDishes);
        
        return setmealVO;
    }

    /**
     * 清理套餐缓存
     * 清理Redis中存储的套餐缓存数据
     * 当套餐数据发生变更时调用，保证缓存一致性
     *
     * @param categoryId 分类ID，如果为null则清理所有套餐缓存
     */
    public void cleanCache(Long categoryId) {
        if (categoryId != null) {
            // 清理指定分类的套餐缓存
            String key = RedisConstant.SETMEAL_KEY + categoryId;
            redisTemplate.delete(key);
            log.info("清理套餐缓存，categoryId: {}", categoryId);
        } else {
            // 清理所有套餐缓存
            Set<String> keys = redisTemplate.keys(RedisConstant.SETMEAL_KEY + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("清理所有套餐缓存，数量: {}", keys.size());
            }
        }
    }
    
    /**
     * 套餐分页查询
     * 支持按套餐名称、分类、状态等条件查询，使用PageHelper进行分页
     *
     * @param setmealPageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return PageResult 分页结果，包含总记录数和套餐列表
     */
    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        log.info("套餐分页查询：{}", setmealPageQueryDTO);
        
        // 开始分页查询
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());
        
        // 执行查询 - 使用pageQuery方法，会关联查询categoryName
        Page<SetmealVO> page = setmealMapper.pageQuery(setmealPageQueryDTO);
        
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 新增套餐
     * 创建新的套餐，包含套餐基本信息和套餐菜品关联信息
     * 默认状态为停售，自动填充创建时间和更新时间，以及创建人和更新人
     * 新增后清理相关分类的缓存
     *
     * @param setmealDTO 套餐信息，包含名称、分类、价格、图片、描述、套餐菜品列表等
     */
    @Transactional
    public void save(SetmealDTO setmealDTO) {
        log.info("新增套餐：{}", setmealDTO);
        
        // 1. 保存套餐基本信息
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmeal.setStatus(StatusConstant.DISABLE); // 默认停售
        setmealMapper.insert(setmeal);
        
        // 2. 保存套餐菜品关系
        Long setmealId = setmeal.getId();
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            setmealDishes.forEach(dish -> dish.setSetmealId(setmealId));
            setmealDishMapper.insertBatch(setmealDishes);
        }
        
        // 3. 清理缓存
        cleanCache(setmealDTO.getCategoryId());
    }

    /**
     * 修改套餐
     * 更新套餐的基本信息和套餐菜品关联信息
     * 先删除原有套餐菜品关系，再插入新的关系
     * 自动更新更新时间和更新人
     * 修改后清理相关分类的缓存
     *
     * @param setmealDTO 套餐信息，必须包含套餐ID
     */
    @Transactional
    public void update(SetmealDTO setmealDTO) {
        log.info("修改套餐：{}", setmealDTO);
        
        // 1. 更新套餐基本信息
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        setmealMapper.update(setmeal);
        
        // 2. 删除原有的套餐菜品关系
        setmealDishMapper.deleteBySetmealId(setmealDTO.getId());
        
        // 3. 重新插入套餐菜品关系
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            setmealDishes.forEach(dish -> dish.setSetmealId(setmealDTO.getId()));
            setmealDishMapper.insertBatch(setmealDishes);
        }
        
        // 4. 清理缓存
        cleanCache(setmealDTO.getCategoryId());
    }

    /**
     * 批量删除套餐
     * 根据套餐ID列表批量删除套餐及其关联的套餐菜品数据
     * 如果套餐在售则不允许删除
     * 删除后清理所有套餐缓存
     *
     * @param ids 套餐ID列表
     * @throws SetmealEnableFailedException 套餐在售，不允许删除
     */
    @Transactional
    public void deleteBatch(List<Long> ids) {
        log.info("批量删除套餐：{}", ids);
        
        // 检查套餐是否能够删除（是否在起售中）
        for (Long id : ids) {
            Setmeal setmeal = setmealMapper.getById(id);
            if (setmeal != null && StatusConstant.ENABLE.equals(setmeal.getStatus())) {
                throw new SetmealEnableFailedException("套餐在起售中，不能删除");
            }
        }
        
        // 删除套餐和菜品关联关系
        for (Long id : ids) {
            setmealMapper.deleteById(id);
            setmealDishMapper.deleteBySetmealId(id);
        }
        
        // 清理所有缓存
        cleanCache(null);
    }

    /**
     * 启用或禁用套餐
     * 修改套餐的状态，0-停售，1-起售
     * 如果套餐内包含未启售的菜品，则不允许启售
     * 自动更新更新时间和更新人
     * 修改后清理相关分类的缓存
     *
     * @param status 套餐状态，0-停售，1-起售
     * @param id 套餐ID
     * @throws SetmealEnableFailedException 套餐内包含未启售菜品，无法启售
     */
    @Transactional
    public void startOrStop(Integer status, Long id) {
        log.info("启用或停用套餐：status={}, id={}", status, id);
        
        // 如果是启用操作，需要检查套餐内的菜品是否都在起售状态
        if (StatusConstant.ENABLE.equals(status)) {
            List<SetmealDish> setmealDishes = setmealDishMapper.getBySetmealId(id);
            if (setmealDishes != null && !setmealDishes.isEmpty()) {
                for (SetmealDish setmealDish : setmealDishes) {
                    Dish dish = dishMapper.getById(setmealDish.getDishId());
                    if (dish != null && StatusConstant.DISABLE.equals(dish.getStatus())) {
                        throw new SetmealEnableFailedException("套餐内包含未启售菜品，无法启售");
                    }
                }
            }
        }
        
        // 更新套餐状态
        Setmeal setmeal = Setmeal.builder()
                .id(id)
                .status(status)
                .build();
        setmealMapper.update(setmeal);
        
        // 清理缓存
        Setmeal sm = setmealMapper.getById(id);
        if (sm != null) {
            cleanCache(sm.getCategoryId());
        }
    }
}


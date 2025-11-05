package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.BaseException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.utils.ExcelUtil;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 菜品服务实现类
 * 提供菜品相关的业务逻辑处理，包括新增、修改、删除、查询、启用/禁用、批量导入等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 新增菜品
     * 创建新的菜品，包含菜品基本信息和口味信息
     * 默认状态为停售，自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param dishDTO 菜品信息，包含名称、分类、价格、图片、描述、口味列表等
     */
    @Transactional
    public void save(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dish.setStatus(StatusConstant.DISABLE);
        dishMapper.insert(dish);

        Long dishId = dish.getId();
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(flavor -> flavor.setDishId(dishId));
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    /**
     * 分页查询菜品
     * 支持按菜品名称、分类、状态等条件查询，使用PageHelper进行分页
     *
     * @param dishPageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return PageResult 分页结果，包含总记录数和菜品列表
     */
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        com.github.pagehelper.PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        com.github.pagehelper.Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 批量删除菜品
     * 根据菜品ID列表批量删除菜品及其关联的口味数据
     * 如果菜品在售则不允许删除（需要在Controller层或Service层检查）
     *
     * @param ids 菜品ID列表
     * @throws DeletionNotAllowedException 菜品在售，不允许删除
     */
    @Transactional
    public void deleteBatch(List<Long> ids) {
        // 删除菜品数据
        for (Long id : ids) {
            dishMapper.deleteById(id);
            // 删除菜品关联的口味数据
            dishFlavorMapper.deleteByDishId(id);
        }
    }

    /**
     * 根据ID查询菜品和口味
     * 查询指定菜品的详细信息，包括菜品基本信息和口味列表
     *
     * @param id 菜品ID
     * @return DishVO 菜品信息，包含菜品和口味列表
     */
    public DishVO getByIdWithFlavor(Long id) {
        // 查询菜品基本信息
        Dish dish = dishMapper.getById(id);
        
        // 查询菜品口味信息
        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(id);
        
        // 封装到VO
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(flavors);
        
        return dishVO;
    }

    /**
     * 修改菜品和口味
     * 更新菜品的基本信息和口味信息
     * 先删除原有口味数据，再插入新的口味数据
     * 自动更新更新时间和更新人
     *
     * @param dishDTO 菜品信息，必须包含菜品ID
     */
    @Transactional
    public void updateWithFlavor(DishDTO dishDTO) {
        // 修改菜品基本信息
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.update(dish);
        
        // 删除原有的口味数据
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        
        // 插入新的口味数据
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && !flavors.isEmpty()) {
            flavors.forEach(flavor -> flavor.setDishId(dishDTO.getId()));
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    /**
     * 启用或禁用菜品
     * 修改菜品的状态，0-停售，1-起售
     * 自动更新更新时间和更新人
     *
     * @param status 菜品状态，0-停售，1-起售
     * @param id 菜品ID
     */
    public void startOrStop(Integer status, Long id) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(dish);
    }

    /**
     * 根据分类ID查询菜品列表
     * 查询指定分类下的所有菜品，只返回起售状态的菜品
     * 包含菜品基本信息和口味列表
     *
     * @param categoryId 分类ID
     * @return List<DishVO> 菜品列表，包含菜品和口味信息
     */
    public List<DishVO> listByCategoryId(Long categoryId) {
        //查询菜品基本信息
        List<Dish> dishList = dishMapper.list(Dish.builder()
                .categoryId(categoryId)
                .status(1)
                .build());

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish dish : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);

            //查询菜品口味信息
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(dish.getId());
            dishVO.setFlavors(flavors);

            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 根据分类ID查询菜品列表（带口味）
     * 查询指定分类下的所有菜品，只返回起售状态的菜品
     * 包含菜品基本信息和口味列表
     *
     * @param categoryId 分类ID
     * @return List<DishVO> 菜品列表，包含菜品和口味信息
     */
    public List<DishVO> listWithFlavor(Long categoryId) {
        //查询菜品基本信息
        List<Dish> dishList = dishMapper.list(Dish.builder()
                .categoryId(categoryId)
                .status(1)
                .build());

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish dish : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);

            //查询菜品口味信息
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(dish.getId());
            dishVO.setFlavors(flavors);

            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 菜品搜索
     * 根据菜品名称搜索菜品，只返回起售状态的菜品
     * 包含菜品基本信息和口味列表
     *
     * @param name 菜品名称（模糊查询）
     * @return List<DishVO> 菜品列表，包含菜品和口味信息
     */
    public List<DishVO> searchDishes(String name) {
        //查询菜品基本信息
        List<Dish> dishList = dishMapper.list(Dish.builder()
                .name(name)
                .status(1)
                .build());

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish dish : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(dish, dishVO);

            //查询菜品口味信息
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(dish.getId());
            dishVO.setFlavors(flavors);

            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 从Excel文件批量导入菜品
     * 读取Excel文件中的菜品数据，批量插入到数据库
     * 支持菜品基本信息的导入，包括名称、分类、价格、描述、图片等
     * 数据校验：必填字段校验、分类存在性校验、价格格式校验等
     *
     * @param file Excel文件，必须是.xlsx格式
     * @return int 导入成功的菜品数量
     * @throws IOException 文件读取失败
     * @throws BaseException Excel文件格式错误或数据校验失败
     */
    @Transactional
    public int importDishes(MultipartFile file) throws IOException {
        log.info("开始导入菜品数据，文件名：{}", file.getOriginalFilename());
        
        // 校验文件类型
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.endsWith(".xlsx")) {
            throw new BaseException("请上传.xlsx格式的Excel文件");
        }
        
        // 读取Excel文件，表头在第0行，数据从第1行开始
        List<Map<String, String>> dataList = ExcelUtil.readExcel(file.getInputStream(), 0, 1);
        
        if (dataList.isEmpty()) {
            throw new BaseException("Excel文件中没有数据");
        }
        
        log.info("成功读取{}条数据", dataList.size());
        
        // 转换为Dish实体列表
        List<Dish> dishes = new ArrayList<>();
        Long currentUserId = BaseContext.getCurrentId();
        LocalDateTime now = LocalDateTime.now();
        
        for (int i = 0; i < dataList.size(); i++) {
            Map<String, String> row = dataList.get(i);
            
            try {
                // 获取必填字段
                String name = row.get("菜品名称");
                String categoryName = row.get("分类名称");
                String priceStr = row.get("价格");
                
                // 校验必填字段
                if (name == null || name.trim().isEmpty()) {
                    log.warn("第{}行：菜品名称不能为空，跳过", i + 2);
                    continue;
                }
                
                if (categoryName == null || categoryName.trim().isEmpty()) {
                    log.warn("第{}行：分类名称不能为空，跳过", i + 2);
                    continue;
                }
                
                if (priceStr == null || priceStr.trim().isEmpty()) {
                    log.warn("第{}行：价格不能为空，跳过", i + 2);
                    continue;
                }
                
                // 根据分类名称查询分类ID
                Category category = categoryMapper.getByName(categoryName.trim());
                if (category == null) {
                    log.warn("第{}行：分类'{}'不存在，跳过", i + 2, categoryName);
                    continue;
                }
                
                // 转换价格
                BigDecimal price;
                try {
                    price = ExcelUtil.toBigDecimal(priceStr);
                    if (price.compareTo(BigDecimal.ZERO) <= 0) {
                        log.warn("第{}行：价格必须大于0，跳过", i + 2);
                        continue;
                    }
                } catch (Exception e) {
                    log.warn("第{}行：价格格式错误，跳过", i + 2);
                    continue;
                }
                
                // 获取可选字段
                String description = row.getOrDefault("描述", "");
                String image = row.getOrDefault("图片", "");
                
                // 创建Dish实体
                Dish dish = Dish.builder()
                        .name(name.trim())
                        .categoryId(category.getId())
                        .price(price)
                        .description(description.trim())
                        .image(image.trim())
                        .status(StatusConstant.DISABLE) // 默认停售
                        .createTime(now)
                        .updateTime(now)
                        .createUser(currentUserId)
                        .updateUser(currentUserId)
                        .build();
                
                dishes.add(dish);
                
            } catch (Exception e) {
                log.error("第{}行数据处理失败：{}", i + 2, e.getMessage());
            }
        }
        
        if (dishes.isEmpty()) {
            throw new BaseException("没有有效的数据可以导入");
        }
        
        // 批量插入
        dishMapper.insertBatch(dishes);
        
        log.info("成功导入{}条菜品数据", dishes.size());
        return dishes.size();
    }
}
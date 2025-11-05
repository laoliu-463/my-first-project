package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.BaseException;
import com.sky.exception.PasswordErrorException;
import com.sky.exception.UsernameAlreadyExistsException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import com.sky.utils.ValidationUtils;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 员工服务实现类
 * 提供员工相关的业务逻辑处理，包括登录、新增、修改、查询、启用/禁用等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 员工登录
     * 验证用户名和密码，支持BCrypt加密密码和明文密码（兼容性处理）
     *
     * @param employeeLoginDTO 登录请求参数，包含用户名和密码
     * @return Employee 登录成功的员工信息
     * @throws AccountNotFoundException 账号不存在
     * @throws PasswordErrorException 密码错误
     * @throws AccountLockedException 账号已锁定
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        Employee employee = employeeMapper.getByUsername(username);

        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        // 临时支持明文密码验证（用于测试）
        String storedPassword = employee.getPassword();
        boolean passwordMatches = false;
        
        // 检查是否是BCrypt格式
        if (storedPassword.startsWith("$2a$")) {
            passwordMatches = passwordEncoder.matches(password, storedPassword);
        } else {
            // 明文密码直接比较
            passwordMatches = password.equals(storedPassword);
        }
        
        if (!passwordMatches) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        return employee;
    }

    /**
     * 新增员工
     * 创建新的员工账号，默认密码为123456（BCrypt加密），状态为启用
     * 自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param employeeDTO 员工信息，包含用户名、姓名、手机号、性别、身份证号等
     * @throws UsernameAlreadyExistsException 用户名已存在
     * @throws BaseException 数据校验失败或无法获取当前登录用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(EmployeeDTO employeeDTO) {
        // 唯一性校验
        if (employeeMapper.getByUsername(employeeDTO.getUsername()) != null) {
            throw new UsernameAlreadyExistsException(MessageConstant.USERNAME_ALREADY_EXISTS);
        }

        // 综合校验
        String validationError = ValidationUtils.validateEmployeeInfo(
            employeeDTO.getUsername(),
            employeeDTO.getName(),
            employeeDTO.getPhone(),
            employeeDTO.getSex(),
            employeeDTO.getIdNumber()
        );
        if (validationError != null) {
            throw new BaseException(validationError);
        }

        LocalDateTime now = LocalDateTime.now();
        Employee employee = Employee.builder()
                .username(employeeDTO.getUsername().trim())
                .name(employeeDTO.getName())
                .password(passwordEncoder.encode("123456"))
                .phone(employeeDTO.getPhone())
                .sex(employeeDTO.getSex())
                .idNumber(employeeDTO.getIdNumber())
                .status(StatusConstant.ENABLE)
                .createTime(now)
                .updateTime(now)
                .build();
        Long currentUserId = BaseContext.getCurrentId();
        log.info("从ThreadLocal获取当前用户ID: {}", currentUserId);
        
        if (currentUserId == null) {
            log.warn("警告：无法获取当前用户ID，BaseContext.getCurrentId()返回null");
            throw new BaseException("无法获取当前登录用户信息，请重新登录");
        }
        
        employee.setCreateUser(currentUserId);
        employee.setUpdateUser(currentUserId);

        employeeMapper.insert(employee);

    }

    /**
     * 分页查询员工
     * 支持按员工姓名模糊查询，使用PageHelper进行分页
     *
     * @param employeePageQueryDTO 分页查询参数，包含页码、每页记录数、员工姓名（可选）
     * @return PageResult 分页结果，包含总记录数和员工列表
     */
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("分页查询参数 - page: {}, pageSize: {}, name: {}", 
                employeePageQueryDTO.getPage(), 
                employeePageQueryDTO.getPageSize(), 
                employeePageQueryDTO.getName());
        
        // 开始分页查询
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        
        // 执行查询
        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);
        
        log.info("查询结果 - total: {}, records size: {}", page.getTotal(), page.getResult().size());
        
        // 封装结果
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 启用或禁用员工账号
     * 修改员工账号的状态，0-禁用，1-启用
     * 自动更新更新时间和更新人
     *
     * @param status 账号状态，0-禁用，1-启用
     * @param id 员工ID
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        log.info("启用禁用员工账号 - id: {}, status: {}", id, status);
        
        // 构建更新对象
        Employee employee = Employee.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();
        
        // 执行更新
        employeeMapper.update(employee);
        
        log.info("员工账号状态更新成功");
    }

    /**
     * 根据ID查询员工信息
     * 查询指定员工的详细信息，密码字段会被隐藏（返回"****"）
     *
     * @param id 员工ID
     * @return Employee 员工信息，如果不存在返回null
     */
    @Override
    public Employee getById(Long id) {
        log.info("根据ID查询员工信息 - id: {}", id);
        Employee employee = employeeMapper.getById(id);
        if (employee != null) {
            // 密码字段置空，不返回给前端
            employee.setPassword("****");
        }
        return employee;
    }

    /**
     * 修改员工信息
     * 更新员工的基本信息，不包括密码和状态
     * 自动更新更新时间和更新人
     *
     * @param employeeDTO 员工信息，必须包含员工ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employee.setUpdateUser(BaseContext.getCurrentId());
        employee.setUpdateTime(LocalDateTime.now());
        
        // 执行更新
        employeeMapper.update(employee);
        
        log.info("员工信息更新成功");
    }
}

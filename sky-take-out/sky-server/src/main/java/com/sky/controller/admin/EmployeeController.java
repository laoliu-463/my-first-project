package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理控制器
 * 提供员工相关的管理接口，包括登录、新增、修改、查询、启用/禁用等功能
 * 
 * @author sky
 * @since 2024-01-01
 */
@RestController
@RequestMapping("/admin/employee")
@Api(tags = "员工相关接口")
@Slf4j
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 员工登录
     * 验证用户名和密码，登录成功后返回JWT令牌
     *
     * @param employeeLoginDTO 登录请求参数，包含用户名和密码
     * @return Result<EmployeeLoginVO> 登录成功返回员工信息和JWT令牌
     * @throws AccountNotFoundException 账号不存在
     * @throws PasswordErrorException 密码错误
     * @throws AccountLockedException 账号已锁定
     */
    @PostMapping("/login")
    @ApiOperation(value = "员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO.getUsername());

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 员工退出登录
     * 当前为简单实现，实际应用中可能需要清除Token或会话信息
     *
     * @return Result<String> 退出成功
     */
    @PostMapping("/logout")
    @ApiOperation(value = "员工退出")
    public Result<String> logout() {
        return Result.success();
    }
    
    /**
     * 新增员工
     * 创建新的员工账号，默认密码为123456，状态为启用
     *
     * @param employeeDTO 员工信息，包含用户名、姓名、手机号、性别、身份证号等
     * @return Result<String> 新增成功
     * @throws UsernameAlreadyExistsException 用户名已存在
     * @throws BaseException 数据校验失败
     */
    @PostMapping
    @ApiOperation("新增员工")
    public Result<String> save(@RequestBody EmployeeDTO employeeDTO){
        log.info("新增员工：{}", employeeDTO);
        employeeService.create(employeeDTO);
        return Result.success();
    }
    
    /**
     * 员工分页查询
     * 支持按员工姓名模糊查询，支持分页
     *
     * @param employeePageQueryDTO 分页查询参数，包含页码、每页记录数、员工姓名（可选）
     * @return Result<PageResult> 分页结果，包含总记录数和员工列表
     */
    @GetMapping("/page")
    @ApiOperation("员工分页查询")
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO){
        log.info("员工分页查询参数：{}", employeePageQueryDTO);
        PageResult pageResult = employeeService.pageQuery(employeePageQueryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 启用或禁用员工账号
     * 修改员工账号的状态，0-禁用，1-启用
     *
     * @param status 账号状态，0-禁用，1-启用
     * @param id 员工ID
     * @return Result<String> 操作成功
     */
    @PostMapping("/status/{status}")
    @ApiOperation("启用禁用员工账号")
    public Result<String> startOrStop(@PathVariable Integer status, Long id){
        log.info("启用禁用员工账号：{}, {}", status, id);
        employeeService.startOrStop(status, id);
        return Result.success();
    }
    
    /**
     * 根据ID查询员工信息
     * 查询指定员工的详细信息，密码字段会被隐藏
     *
     * @param id 员工ID
     * @return Result<Employee> 员工信息
     */
    @GetMapping("/{id}")
    @ApiOperation("根据id查询员工信息")
    public Result<Employee> getById(@PathVariable Long id){
        log.info("根据id查询员工信息：{}", id);
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }
    
    /**
     * 修改员工信息
     * 更新员工的基本信息，不包括密码和状态
     *
     * @param employeeDTO 员工信息，必须包含员工ID
     * @return Result<String> 修改成功
     */
    @PutMapping
    @ApiOperation("修改员工信息")
    public Result<String> update(@RequestBody EmployeeDTO employeeDTO){
        log.info("修改员工信息：{}", employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }
}
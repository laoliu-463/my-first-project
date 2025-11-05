package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

/**
 * 员工服务接口
 * 提供员工相关的业务逻辑方法，包括登录、新增、查询、修改等
 * 
 * @author sky
 * @since 2024-01-01
 */
public interface EmployeeService {

	/**
	 * 员工登录
	 * 验证用户名和密码，返回员工信息
	 * 
	 * @param employeeLoginDTO 员工登录数据传输对象，包含用户名和密码
	 * @return Employee 员工实体对象，包含员工基本信息
	 */
	Employee login(EmployeeLoginDTO employeeLoginDTO);

	/**
	 * 新增员工
	 * 创建新的员工账号，密码默认加密
	 * 
	 * @param employeeDTO 员工数据传输对象，包含员工基本信息
	 */
	void create(EmployeeDTO employeeDTO);

	/**
	 * 分页查询员工
	 * 根据条件分页查询员工列表
	 * 
	 * @param employeePageQueryDTO 员工分页查询数据传输对象，包含页码、每页记录数、员工姓名等查询条件
	 * @return PageResult 分页结果，包含总记录数和员工列表
	 */
	PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

	/**
	 * 启用禁用员工账号
	 * 修改员工账号的启用状态
	 * 
	 * @param status 账号状态：1-启用，0-禁用
	 * @param id 员工ID
	 */
	void startOrStop(Integer status, Long id);

	/**
	 * 根据ID查询员工信息
	 * 
	 * @param id 员工ID
	 * @return Employee 员工信息
	 */
	Employee getById(Long id);

	/**
	 * 修改员工信息
	 * 更新员工的基本信息
	 * 
	 * @param employeeDTO 员工数据传输对象，包含员工ID和要修改的信息
	 */
	void update(EmployeeDTO employeeDTO);
}

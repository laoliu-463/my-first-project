package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 员工数据访问层接口
 * 提供员工相关的数据库操作方法，包括查询、新增、修改、分页查询等
 * 
 * @author sky
 * @since 2024-01-01
 */
@Mapper
public interface EmployeeMapper {

    /**
     * 根据用户名查询员工
     * 用于登录时验证用户名是否存在
     *
     * @param username 用户名
     * @return Employee 员工信息，如果不存在返回null
     */
    @Select("select * from employee where username = #{username}")
    Employee getByUsername(String username);

    /**
     * 新增员工
     * 插入新的员工记录，自动填充创建时间和更新时间，以及创建人和更新人
     *
     * @param employee 员工信息，包含用户名、姓名、密码、手机号等
     */
    @AutoFill(value = OperationType.INSERT)
    @Insert("insert into employee (username, name, password, phone, sex, id_number, status, create_time, update_time, create_user, update_user) " +
            "values (#{username}, #{name}, #{password}, #{phone}, #{sex}, #{idNumber}, #{status}, #{createTime}, #{updateTime}, #{createUser}, #{updateUser})")
    void insert(Employee employee);

    /**
     * 分页查询员工
     * 支持按员工姓名、用户名等条件查询，使用PageHelper进行分页
     *
     * @param employeePageQueryDTO 分页查询参数，包含页码、每页记录数、查询条件等
     * @return Page<Employee> 分页结果，包含总记录数和员工列表
     */
    Page<Employee> pageQuery(EmployeePageQueryDTO employeePageQueryDTO);

    /**
     * 动态更新员工信息
     * 根据员工ID更新员工信息，只更新非空字段
     * 自动填充更新时间和更新人
     *
     * @param employee 员工信息，必须包含员工ID
     */
    @AutoFill(value = OperationType.UPDATE)
    void update(Employee employee);

    /**
     * 根据ID查询员工信息
     * 查询指定员工的详细信息
     *
     * @param id 员工ID
     * @return Employee 员工信息，如果不存在返回null
     */
    @Select("select * from employee where id = #{id}")
    Employee getById(Long id);

}

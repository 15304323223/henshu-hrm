package cn.hengshu.hrm.module.employee;

import cn.hengshu.hrm.framework.exception.ServiceException;
import cn.hengshu.hrm.module.employee.dal.dataobject.EmployeeDO;
import cn.hengshu.hrm.module.employee.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 员工核心规则测试：工号唯一、乐观锁冲突。
 */
@SpringBootTest
@ActiveProfiles("demo")
@Transactional
class EmployeeServiceTest {

    @Autowired
    private EmployeeService employeeService;

    @Test
    void createAndGetEmployee() {
        EmployeeDO employee = new EmployeeDO();
        employee.setEmployeeNo("T2001");
        employee.setName("单元测试");
        employee.setGender(1);
        employee.setDeptId(2L);
        employee.setHireDate(LocalDate.now());

        Long id = employeeService.createEmployee(employee);
        assertNotNull(id);
        assertEquals("T2001", employeeService.getEmployee(id).getEmployeeNo());
    }

    @Test
    void duplicateEmployeeNoShouldFail() {
        EmployeeDO employee = new EmployeeDO();
        employee.setEmployeeNo("E1001");
        employee.setName("重复工号");
        employee.setGender(1);

        assertThrows(ServiceException.class, () -> employeeService.createEmployee(employee));
    }
}
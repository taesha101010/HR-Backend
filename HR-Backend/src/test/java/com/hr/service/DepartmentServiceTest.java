package com.hr.service;

import com.hr.dto.member1.request.CreateDepartmentRequest;
import com.hr.dto.member1.request.UpdateDepartmentRequest;
import com.hr.dto.member1.response.DepartmentEmployeePageResponse;
import com.hr.dto.member1.response.DepartmentPageResponse;
import com.hr.dto.member1.response.DepartmentResponse;

import com.hr.entity.Department;
import com.hr.entity.Employee;
import com.hr.entity.Job;

import com.hr.exception.DepartmentNotFoundException;
import com.hr.exception.DuplicateDepartmentException;

import com.hr.repository.DepartmentRepository;
import com.hr.repository.EmployeeRepository;
import com.hr.repository.LocationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LocationRepository locationRepository;

    @InjectMocks
    private DepartmentService departmentService;

    private Department department;

    @BeforeEach
    void setUp() {

        department = new Department();

        department.setDepartmentId(BigDecimal.valueOf(60));
        department.setDepartmentName("IT");
        department.setManagerId(null);
        department.setLocation(null);
    }

    // TEST 1: Department pagination


    @Test
    void testGetAllDepartments() {

        Pageable pageable = PageRequest.of(
                0,
                5,
                Sort.by("departmentId").ascending()
        );

        Page<Department> mockPage = new PageImpl<>(
                List.of(department),
                pageable,
                1
        );

        when(departmentRepository.findAll(any(Pageable.class)))
                .thenReturn(mockPage);

        DepartmentPageResponse response =
                departmentService.getAllDepartments(0, null);

        assertNotNull(response);
        assertEquals(1, response.content().size());

        assertEquals(
                "IT",
                response.content().get(0).departmentName()
        );

        assertEquals(0, response.currentPage());
        assertEquals(5, response.pageSize());

        verify(departmentRepository)
                .findAll(any(Pageable.class));
    }


    // TEST 2: Department search

    @Test
    void testSearchDepartments() {

        when(departmentRepository
                .findByDepartmentNameContainingIgnoreCase(
                        eq("IT"),
                        any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(department)));

        DepartmentPageResponse response =
                departmentService.getAllDepartments(0, "IT");

        assertEquals(1, response.content().size());
        assertEquals("IT",
                response.content().get(0).departmentName());
    }

    // TEST 3: Invalid page number

    @Test
    void testNegativePageNumber() {

        assertThrows(
                IllegalArgumentException.class,
                () -> departmentService
                        .getAllDepartments(-1, null)
        );
    }

    // TEST 4: Get department by ID

    @Test
    void testGetDepartmentById() {

        when(departmentRepository.findById(
                BigDecimal.valueOf(60)))
                .thenReturn(Optional.of(department));

        DepartmentResponse response =
                departmentService.getDepartmentById(
                        BigDecimal.valueOf(60));

        assertEquals("IT", response.departmentName());
        assertEquals(BigDecimal.valueOf(60),
                response.departmentId());
    }

    // TEST 5: Department not found

    @Test
    void testDepartmentNotFound() {

        BigDecimal id = BigDecimal.valueOf(9999);

        when(departmentRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                DepartmentNotFoundException.class,
                () -> departmentService.getDepartmentById(id)
        );
    }

    // TEST 6: Create department

    @Test
    void testCreateDepartment() {

        CreateDepartmentRequest request =
                new CreateDepartmentRequest(
                        BigDecimal.valueOf(280),
                        "Cloud Engineering",
                        null,
                        null
                );

        when(departmentRepository.existsById(
                BigDecimal.valueOf(280)))
                .thenReturn(false);

        when(departmentRepository.findAll())
                .thenReturn(List.of(department));

        when(departmentRepository.saveAndFlush(
                any(Department.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        DepartmentResponse response =
                departmentService.createDepartment(request);

        assertEquals("Cloud Engineering",
                response.departmentName());

        assertEquals(BigDecimal.valueOf(280),
                response.departmentId());

        verify(departmentRepository)
                .saveAndFlush(any(Department.class));
    }

    // TEST 7: Duplicate department name

    @Test
    void testDuplicateDepartment() {

        CreateDepartmentRequest request =
                new CreateDepartmentRequest(
                        BigDecimal.valueOf(280),
                        "IT",
                        null,
                        null
                );

        when(departmentRepository.findAll())
                .thenReturn(List.of(department));

        assertThrows(
                DuplicateDepartmentException.class,
                () -> departmentService.createDepartment(request)
        );

        verify(departmentRepository, never())
                .saveAndFlush(any(Department.class));
    }

    // TEST 8: Update department

    @Test
    void testUpdateDepartment() {

        BigDecimal id = BigDecimal.valueOf(60);

        UpdateDepartmentRequest request =
                new UpdateDepartmentRequest(
                        "Information Technology",
                        null,
                        null
                );

        when(departmentRepository.findById(id))
                .thenReturn(Optional.of(department));

        when(departmentRepository.findAll())
                .thenReturn(List.of(department));

        when(departmentRepository.saveAndFlush(
                any(Department.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        DepartmentResponse response =
                departmentService.updateDepartment(id, request);

        assertEquals("Information Technology",
                response.departmentName());

        verify(departmentRepository)
                .saveAndFlush(any(Department.class));
    }

    // TEST 9: Employees belonging to department

    @Test
    void testGetEmployeesByDepartment() {

        BigDecimal departmentId = BigDecimal.valueOf(60);

        Employee employee = new Employee();
        employee.setEmployeeId(BigDecimal.valueOf(103));
        employee.setFirstName("Alexander");
        employee.setLastName("James");
        employee.setEmail("AJAMES");

        Job job = new Job();
        job.setJobId("IT_PROG");
        job.setJobTitle("Programmer");

        employee.setJob(job);
        employee.setDepartment(department);

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.of(department));

        when(employeeRepository
                .findByDepartment_DepartmentId(
                        eq(departmentId),
                        any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee)));

        DepartmentEmployeePageResponse response =
                departmentService.getEmployeesByDepartment(
                        departmentId,
                        0
                );

        assertEquals(1, response.content().size());

        assertEquals(
                "Alexander James",
                response.content().get(0).employeeName()
        );

        assertEquals(
                "Programmer",
                response.content().get(0).jobTitle()
        );

        assertNull(response.content().get(0).salary());
    }

    // TEST 10: Invalid department during employee lookup

    @Test
    void testEmployeesDepartmentNotFound() {

        BigDecimal departmentId = BigDecimal.valueOf(9999);

        when(departmentRepository.findById(departmentId))
                .thenReturn(Optional.empty());

        assertThrows(
                DepartmentNotFoundException.class,
                () -> departmentService
                        .getEmployeesByDepartment(departmentId, 0)
        );

        verifyNoInteractions(employeeRepository);
    }
}

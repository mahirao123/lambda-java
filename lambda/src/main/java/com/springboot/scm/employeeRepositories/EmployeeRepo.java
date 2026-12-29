package com.springboot.scm.employeeRepositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.springboot.scm.employeeEntities.EmployeeDetails;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepo extends JpaRepository<EmployeeDetails,String> {
	


	List<EmployeeDetails> findByRole(String role);
	
	Optional<EmployeeDetails> findByPhoneNumber(String phoneNumber);

	

	List<EmployeeDetails> findByName(String name);

	Optional<EmployeeDetails> findByEmail(String email);

	
    List<EmployeeDetails> findByRoleIgnoreCase(String role);

    List<EmployeeDetails> findByRoleIgnoreCaseAndEnabledTrue(
            String role
    );
    
 

    boolean existsByEmailAndEmployeeIdNot(String email, String employeeId);

    List<EmployeeDetails> findByNameContainingIgnoreCase(String name);

 // Total employees excluding admin
    @Query("""
        SELECT COUNT(e)
        FROM EmployeeDetails e
        WHERE e.role IS NULL OR e.role <> :excludedRole
    """)
    long countNonAdminEmployees(
            @Param("excludedRole") String excludedRole
    );

    // Active employees excluding admin
    @Query("""
        SELECT COUNT(e)
        FROM EmployeeDetails e
        WHERE (e.role IS NULL OR e.role <> :excludedRole)
        AND e.enabled = true
    """)
    long countActiveNonAdminEmployees(
            @Param("excludedRole") String excludedRole
    );

    // Inactive employees excluding admin
    @Query("""
        SELECT COUNT(e)
        FROM EmployeeDetails e
        WHERE (e.role IS NULL OR e.role <> :excludedRole)
        AND e.enabled = false
    """)
    long countInactiveNonAdminEmployees(
            @Param("excludedRole") String excludedRole
    );

    // Active employees with ID card enabled
    @Query("""
        SELECT COUNT(e)
        FROM EmployeeDetails e
        WHERE (e.role IS NULL OR e.role <> :excludedRole)
        AND e.enabled = true
        AND e.idCard = true
    """)
    long countActiveEmployeesWithIdCard(
            @Param("excludedRole") String excludedRole
    );

    // Active employees with ID card disabled
    @Query("""
        SELECT COUNT(e)
        FROM EmployeeDetails e
        WHERE (e.role IS NULL OR e.role <> :excludedRole)
        AND e.enabled = true
        AND e.idCard = false
    """)
    long countActiveEmployeesWithoutIdCard(
            @Param("excludedRole") String excludedRole
    );

    // Role-wise employee statistics
    @Query("""
        SELECT e.role AS role, COUNT(e) AS total
        FROM EmployeeDetails e
        WHERE e.role IS NOT NULL
        AND e.role <> :excludedRole
        GROUP BY e.role
        ORDER BY COUNT(e) DESC
    """)
    List<RoleCount> getEmployeeCountByRole(
            @Param("excludedRole") String excludedRole
    );

    // Recently joined employees
    @Query("""
        SELECT e
        FROM EmployeeDetails e
        WHERE (e.role IS NULL OR e.role <> :excludedRole)
        AND e.joiningDate IS NOT NULL
        ORDER BY e.joiningDate DESC
    """)
    List<EmployeeDetails> findRecentJoinedEmployees(
            @Param("excludedRole") String excludedRole,
            Pageable pageable
    );

    // Projection for role-wise statistics
    interface RoleCount {
        String getRole();
        Long getTotal();
    }
}


package com.springboot.scm.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.FinanceCategory;
import com.springboot.scm.enums.FinanceCategoryType;

@Repository
public interface FinanceCategoryRepo
        extends JpaRepository<FinanceCategory, Long> {

    List<FinanceCategory> findByEnabledTrue();

    List<FinanceCategory> findByCategoryTypeAndEnabledTrue(
            FinanceCategoryType type);

    boolean existsByNameIgnoreCase(String name);
}

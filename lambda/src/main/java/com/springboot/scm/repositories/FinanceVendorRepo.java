
package com.springboot.scm.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.springboot.scm.entities.FinanceVendor;
@Repository
public interface FinanceVendorRepo
        extends JpaRepository<FinanceVendor, Long> {

    List<FinanceVendor> findByEnabledTrue();

    boolean existsByVendorCode(String vendorCode);
}


package com.springboot.scm.services;

import java.util.List;
import java.util.Map;

import com.springboot.scm.entities.FinanceTransaction;

public interface FinanceReportService {

    Map<String, Object> getFinanceReport();

    List<FinanceTransaction> getAllReportTransactions();
}

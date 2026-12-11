
package com.springboot.scm.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "finance_vendors")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinanceVendor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String vendorCode;

    @NotBlank
    @Column(nullable = false)
    private String vendorName;

    private String businessName;

    @Email
    private String email;

    private String phone;

    @Column(length = 1500)
    private String address;

    private String gstNumber;
    private String panNumber;

    private String bankName;
    private String accountHolderName;

    // Restrict access to these fields.
    private String accountNumber;
    private String ifscCode;

    @Builder.Default
    private boolean enabled = true;
}

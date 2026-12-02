
package org.example.ebankservice.controllers;

import org.example.ebankservice.entities.BankAccount;
import org.example.ebankservice.feign.CustomerRestClient;
import org.example.ebankservice.model.Customer;
import org.example.ebankservice.services.EbankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EbankRestControllers {

    private EbankService ebankService;
    private CustomerRestClient customerRestClient;

    public EbankRestControllers(
            EbankService ebankService,
            CustomerRestClient customerRestClient) {
        this.ebankService = ebankService;
        this.customerRestClient = customerRestClient;
    }

    @GetMapping("/accounts")
    public List<BankAccount> getAllBankAccounts() {
        return ebankService.getAllBankAccounts();
    }

    @GetMapping("/accounts/{id}")
    public BankAccount getBankAccountById(@PathVariable String id) {
        BankAccount bankAccount = ebankService.getBankAccountById(id);

        Customer customer = customerRestClient.findCustomerById(
                bankAccount.getCustomerId());

        bankAccount.setCustomer(customer);

        return bankAccount;
    }

    @PostMapping("/accounts")
    public BankAccount save(@RequestBody BankAccount bankAccount) {
        return ebankService.save(bankAccount);
    }
}


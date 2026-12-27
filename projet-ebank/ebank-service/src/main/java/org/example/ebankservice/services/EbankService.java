package org.example.ebankservice.services;

import org.example.ebankservice.entities.BankAccount;
import org.example.ebankservice.repository.BankAccountRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {
    private BankAccountRepository  accountRepository;


    public EbankService(BankAccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    @McpTool(description = "Get all bank accounts (id, createdAt, type, customerId, balance)")
    public List<BankAccount> getAllBankAccounts (){
        return accountRepository.findAll();
    }
    @McpTool(description = "Get a bank account by its id")
    public BankAccount getBankAccountById(@McpToolParam(description = "The bank account id") String id){
        return accountRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Account Not Found "));
    }
    @McpTool(description = "Save a new bank account")
    public BankAccount save(@McpToolParam(description = "The bank account to save, with its balance, its type (CURRENT-ACCOUNT or SAVING-ACCOUNT) and its customerId") BankAccount bankAccount){
        bankAccount.setId(UUID.randomUUID().toString());
        bankAccount.setCreatedAt(new Date());
        return accountRepository.save(bankAccount);
    }
}

package com.blessy.digital_wallet.account;

import com.blessy.digital_wallet.common.exception.AccessDeniedException;
import com.blessy.digital_wallet.common.exception.ResourceNotFoundException;
import com.blessy.digital_wallet.security.CurrentUserService;
import com.blessy.digital_wallet.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CurrentUserService currentUserService;

    public AccountService(AccountRepository accountRepository,
                          CurrentUserService currentUserService) {
        this.accountRepository = accountRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        User owner = currentUserService.getCurrentUser();

        Account account = new Account(generateAccountNumber(), owner, request.currency());
        Account saved = accountRepository.save(account);
        return AccountResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));

        checkOwnership(account);
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts() {
        User currentUser = currentUserService.getCurrentUser();

        return accountRepository.findByOwnerId(currentUser.getId())
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    private void checkOwnership(Account account) {
        if (currentUserService.isAdmin()) {
            return;
        }
        User currentUser = currentUserService.getCurrentUser();
        if (!account.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have access to this account");
        }
    }

    private String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
}
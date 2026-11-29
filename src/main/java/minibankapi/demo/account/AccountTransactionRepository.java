package minibankapi.demo.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long>{
    Page<AccountTransaction> findByAccountIdOrderByCreatedAtDescIdDesc(Long accountId, Pageable pageable);

}

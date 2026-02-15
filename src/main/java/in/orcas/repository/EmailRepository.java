package in.orcas.repository;

import in.orcas.entity.Email;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {
    
    List<Email> findAllByOrderByReceivedDateDesc();
    
    List<Email> findByStatus(String status);
    
    List<Email> findByDepartment(String department);
    
    long countByStatus(String status);
    
    long countByDepartment(String department);
}

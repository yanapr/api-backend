package jar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jar.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	User findByUsername(String username);
    // כאן הקסם קורה! 
    // ה-JpaRepository כבר כולל פונקציות מוכנות כמו:
    // save(), findById(), findAll(), delete()
}
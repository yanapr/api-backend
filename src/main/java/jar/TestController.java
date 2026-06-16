package jar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jar.model.User;
import jar.repository.UserRepository;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
public class TestController {

	@Autowired
	private UserRepository userRepository;

	@PostMapping("/create")
	public String createSecureUser(@RequestBody User user) {

		// 1. אנחנו לוקחות את הסיסמה הגלויה שהמשתמש שלח
		String plainPassword = user.getPassword();

		// 2. מעבירות אותה דרך ה"מטחנה" של BCrypt כדי לייצר ג'יבריש
		String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());

		// 3. מעדכנות את אובייקט המשתמש עם הסיסמה המוצפנת החדשה
		user.setPassword(hashedPassword);

		// 4. שומרות במסד הנתונים (הפעם נשמר רק הג'יבריש!)
		userRepository.save(user);

		return "Secure user " + user.getUsername() + " created successfully with an encrypted password!";
	}

	@GetMapping("/find")
	public String findUser(@RequestParam String username) {
		// אנחנו מבקשות מה-Repository למצוא את המשתמש לפי השם שלו
		User user = userRepository.findByUsername(username);

		// בודקות אם המשתמש בכלל קיים במסד הנתונים
		if (user != null) {
			return "Found User! -> ID: " + user.getId() + " | Username: " + user.getUsername() + " | Password: "
					+ user.getPassword();
		} else {
			return "Sorry, the user '" + username + "' was not found in the database.";
		}
	}

	@DeleteMapping("/delete")
	public String deleteUser(@RequestParam Long id) {
		// 1. בודקות בעזרת ה-Repository אם המשתמש בכלל קיים בדאטה-בייס
		if (userRepository.existsById(id)) {

			// 2. אם הוא קיים, מוחקות אותו לפי ה-ID שלו
			userRepository.deleteById(id);
			return "User with ID " + id + " was deleted successfully!";

		} else {
			// 3. אם ה-ID לא קיים, מחזירות הודעה מתאימה ולא קורסות
			return "User with ID " + id + " does not exist in the database.";
		}
	}

	@GetMapping("/all")
	public List<User> getAllUsers() {
		return userRepository.findAll();

	}

	@PutMapping("/update")
	public String updateUser(@RequestParam Long id, @RequestBody User updatedDetails) {
		// 1. מחפשות את המשתמש הקיים בבסיס הנתונים לפי ה-ID שלו
		// השימוש ב-Optional הוא הדרך של Java להגיד שהמשתמש יכול להיות קיים או לא קיים
		java.util.Optional<User> optionalUser = userRepository.findById(id);

		if (optionalUser.isPresent()) {
			User existingUser = optionalUser.get(); // מוציאות את המשתמש האמיתי מתוך ה-Optional

			// 2. מעדכנות את שם המשתמש החדש שהגיע מה-Body
			existingUser.setUsername(updatedDetails.getUsername());

			// 3. לוקחות את הסיסמה החדשה, מריצות אותה במטחנת ה-BCrypt ושומרות אותה מוצפנת!
			String hashedPassword = BCrypt.hashpw(updatedDetails.getPassword(), BCrypt.gensalt());
			existingUser.setPassword(hashedPassword);

			// 4. שומרות חזרה למסד הנתונים (הפעם זה יתבצע כעדכון)
			userRepository.save(existingUser);

			return "User with ID " + id + " was updated successfully!";
		} else {
			return "User with ID " + id + " was not found in the database.";
		}
	}
}
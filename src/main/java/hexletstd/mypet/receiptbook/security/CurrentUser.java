package hexletstd.mypet.receiptbook.security;

import hexletstd.mypet.receiptbook.exceptions.UnauthorizedException;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.repository.UserRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
	private final UserRepository userRepository;

	public CurrentUser(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public User getOrNull() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null
				|| !authentication.isAuthenticated()
				|| authentication instanceof AnonymousAuthenticationToken) {
			return null;
		}

		try {
			Long userId = Long.valueOf(authentication.getName());
			return userRepository.findById(userId).orElse(null);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	public User require() {
		User user = getOrNull();
		if (user == null) {
			throw new UnauthorizedException("Authentication required");
		}
		return user;
	}
}

package hexletstd.mypet.receiptbook.security;

import hexletstd.mypet.receiptbook.exceptions.ForbiddenException;
import hexletstd.mypet.receiptbook.exceptions.ResourceNotFoundException;
import hexletstd.mypet.receiptbook.exceptions.UnauthorizedException;
import hexletstd.mypet.receiptbook.model.Book;
import hexletstd.mypet.receiptbook.model.User;
import hexletstd.mypet.receiptbook.model.enums.BookVisibility;
import hexletstd.mypet.receiptbook.model.enums.Role;
import org.springframework.stereotype.Component;

@Component
public class BookAccess {
	public boolean isAdmin(User user) {
		return user != null && user.getRole() == Role.ADMIN;
	}

	public boolean isOwner(Book book, User user) {
		return user != null
				&& user.getId() != null
				&& book.getAuthor() != null
				&& user.getId().equals(book.getAuthor().getId());
	}

	public boolean canRead(Book book, User user) {
		if (book.getVisibility() == BookVisibility.PUBLIC) {
			return true;
		}
		return isOwner(book, user) || isAdmin(user);
	}

	public void checkRead(Book book, User user) {
		if (!canRead(book, user)) {
			throw new ResourceNotFoundException("Book with id " + book.getId() + " not found");
		}
	}

	public boolean canWrite(Book book, User user) {
		return isOwner(book, user) || isAdmin(user);
	}

	public void checkWrite(Book book, User user) {
		checkRead(book, user);
		if (!canWrite(book, user)) {
			throw new ForbiddenException("You don't have permission to modify this book");
		}
	}

	public boolean canDelete(Book book, User user) {
		return canWrite(book, user);
	}

	public void checkDelete(Book book, User user) {
		checkWrite(book, user);
	}

	public User requireUser(User user) {
		if (user == null) {
			throw new UnauthorizedException("Authentication required");
		}
		return user;
	}
}

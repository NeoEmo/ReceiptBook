package hexletStd.myPet.recipebook.DTO.user;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

/**
 * DTO пользователя для передачи данных клиенту и получения данных в HTTP-запросах.
 * <p>
 * Содержит безопасный набор полей модели {@code User}, которые используются
 * в ответах на запросы получения и в запросах создания или изменения пользователя.
 */
@Getter
@Setter
public class UserDTO {
    /**
     * Уникальный идентификатор пользователя.
     */
    private Long id;

    /**
     * Полное имя пользователя.
     */
    private String fullName;

    /**
     * Адрес электронной почты пользователя.
     */
    private String email;

    /**
     * Дата и время создания пользователя.
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * Дата и время последнего обновления пользователя.
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}

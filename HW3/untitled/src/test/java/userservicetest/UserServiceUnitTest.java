package userservicetest;

import dao.UserDaoInterface;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import services.UserService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

    @Mock
    private UserDaoInterface userDao;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
        try {
            var field = UserService.class.getDeclaredField("userDao");
            field.setAccessible(true);
            field.set(userService, userDao);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject mock into UserService", e);
        }
    }

    @Test
    void shouldCreateUserSuccessfully() {

        User userToSave = new User("John Doe", "john@example.com", 30);
        User savedUser = new User("John Doe", "john@example.com", 30);
        savedUser.setId(1L);

        when(userDao.save(any(User.class))).thenReturn(savedUser);

        User result = userService.createUser("John Doe", "john@example.com", 30);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Doe", result.getName());
        assertEquals("john@example.com", result.getEmail());
        assertEquals(30, result.getAge());

        verify(userDao, times(1)).save(any(User.class));
    }

    @Test
    void shouldGetUserByIdSuccessfully() {

        User expectedUser = new User("John Doe", "john@example.com", 30);
        expectedUser.setId(1L);

        when(userDao.findById(1L)).thenReturn(Optional.of(expectedUser));

        Optional<User> result = userService.getUserById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("John Doe", result.get().getName());

        verify(userDao, times(1)).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenUserNotFoundById() {

        when(userDao.findById(anyLong())).thenReturn(Optional.empty());

        Optional<User> result = userService.getUserById(999L);

        assertTrue(result.isEmpty());
        verify(userDao, times(1)).findById(999L);
    }

    @Test
    void shouldGetAllUsers() {

        List<User> expectedUsers = Arrays.asList(
                new User("User1", "user1@example.com", 20),
                new User("User2", "user2@example.com", 30)
        );

        when(userDao.findAll()).thenReturn(expectedUsers);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        verify(userDao, times(1)).findAll();
    }

    @Test
    void shouldUpdateUserSuccessfully() {

        User existingUser = new User("Old Name", "old@example.com", 25);
        existingUser.setId(1L);

        when(userDao.findById(1L)).thenReturn(Optional.of(existingUser));
        when(userDao.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.updateUser(1L, "New Name", "new@example.com", 30);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals("new@example.com", result.getEmail());
        assertEquals(30, result.getAge());

        verify(userDao, times(1)).findById(1L);
        verify(userDao, times(1)).update(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentUser() {

        when(userDao.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            userService.updateUser(999L, "New Name", "new@example.com", 30);
        });

        verify(userDao, times(1)).findById(999L);
        verify(userDao, never()).update(any(User.class));
    }

    @Test
    void shouldDeleteUserSuccessfully() {

        User existingUser = new User("To Delete", "delete@example.com", 40);
        existingUser.setId(1L);

        when(userDao.findById(1L)).thenReturn(Optional.of(existingUser));
        doNothing().when(userDao).delete(1L);

        boolean result = userService.deleteUser(1L);

        assertTrue(result);
        verify(userDao, times(1)).findById(1L);
        verify(userDao, times(1)).delete(1L);
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistentUser() {

        when(userDao.findById(anyLong())).thenReturn(Optional.empty());

        boolean result = userService.deleteUser(999L);

        assertFalse(result);
        verify(userDao, times(1)).findById(999L);
        verify(userDao, never()).delete(anyLong());
    }

    @Test
    void shouldHandleUserWithNullAge() {

        User userToSave = new User("No Age", "noage@example.com", null);
        User savedUser = new User("No Age", "noage@example.com", null);
        savedUser.setId(1L);

        when(userDao.save(any(User.class))).thenReturn(savedUser);

        User result = userService.createUser("No Age", "noage@example.com", null);

        assertNotNull(result);
        assertNull(result.getAge());
        verify(userDao, times(1)).save(any(User.class));
    }
}
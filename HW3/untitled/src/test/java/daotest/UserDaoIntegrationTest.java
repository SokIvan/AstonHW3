package daotest;

import dao.UserDao;
import entity.User;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import utils.HibernateSessionFactoryUtil;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserDaoIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    private static UserDao userDao;

    @BeforeAll
    static void beforeAll() {

        System.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        System.setProperty("hibernate.connection.username", postgres.getUsername());
        System.setProperty("hibernate.connection.password", postgres.getPassword());
        System.setProperty("hibernate.hbm2ddl.auto", "create-drop");

        userDao = new UserDao();
    }

    @AfterAll
    static void afterAll() {
        HibernateSessionFactoryUtil.shutdown();
    }

    @Test
    @Order(1)
    void shouldSaveUser() {

        User user = new User("John Doe", "john@example.com", 30);

        User savedUser = userDao.save(user);

        assertNotNull(savedUser);
        assertNotNull(savedUser.getId());
        assertEquals("John Doe", savedUser.getName());
        assertEquals("john@example.com", savedUser.getEmail());
        assertEquals(30, savedUser.getAge());
        assertNotNull(savedUser.getCreatedAt());
        assertNotNull(savedUser.getUpdatedAt());
    }

    @Test
    @Order(2)
    void shouldFindUserById() {

        User user = new User("Jane Smith", "jane@example.com", 25);
        User savedUser = userDao.save(user);

        Optional<User> foundUser = userDao.findById(savedUser.getId());

        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());
        assertEquals("Jane Smith", foundUser.get().getName());
        assertEquals("jane@example.com", foundUser.get().getEmail());
    }

    @Test
    @Order(3)
    void shouldReturnEmptyWhenUserNotFound() {

        Optional<User> foundUser = userDao.findById(999L);

        assertTrue(foundUser.isEmpty());
    }

    @Test
    @Order(4)
    void shouldFindAllUsers() {

        userDao.save(new User("User1", "user1@example.com", 20));
        userDao.save(new User("User2", "user2@example.com", 30));

        List<User> users = userDao.findAll();

        assertFalse(users.isEmpty());
        assertTrue(users.size() >= 2);
    }

    @Test
    @Order(5)
    void shouldUpdateUser() {

        User user = new User("Old Name", "old@example.com", 40);
        User savedUser = userDao.save(user);

        savedUser.setName("New Name");
        savedUser.setEmail("new@example.com");
        savedUser.setAge(45);
        savedUser.setUpdatedAt();

        User updatedUser = userDao.update(savedUser);

        assertEquals("New Name", updatedUser.getName());
        assertEquals("new@example.com", updatedUser.getEmail());
        assertEquals(45, updatedUser.getAge());
    }

    @Test
    @Order(6)
    void shouldDeleteUser() {

        User user = new User("To Delete", "delete@example.com", 50);
        User savedUser = userDao.save(user);

        userDao.delete(savedUser.getId());

        Optional<User> foundUser = userDao.findById(savedUser.getId());
        assertTrue(foundUser.isEmpty());
    }

    @Test
    @Order(7)
    void shouldHandleUserWithNullAge() {

        User user = new User("No Age", "noage@example.com", null);

        User savedUser = userDao.save(user);

        assertNotNull(savedUser);
        assertNull(savedUser.getAge());
        assertEquals("No Age", savedUser.getName());
    }
}
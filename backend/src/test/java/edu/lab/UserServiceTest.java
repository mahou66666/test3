package edu.lab;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {
    private final UserMapper mapper = mock(UserMapper.class);
    private final UserService service = new UserService(mapper);

    @Test
    void missingUserReturnsError() {
        assertThrows(UserNotFound.class, () -> service.get(9L));
    }

    @Test
    void updateUsesPathId() {
        when(mapper.update(any())).thenReturn(1);
        User user = service.update(7L, new UserForm(" alice ", "Alice", "a@example.org"));
        assertEquals(7L, user.getId());
        assertEquals("alice", user.getUsername());
        verify(mapper).update(user);
    }
}

package edu.lab;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    private final UserMapper mapper;

    public UserService(UserMapper mapper) {
        this.mapper = mapper;
    }

    public List<User> list() {
        return mapper.findAll();
    }

    public User get(Long id) {
        User user = mapper.findById(id);
        if (user == null) throw new UserNotFound();
        return user;
    }

    public User create(UserForm form) {
        User user = form.toUser();
        mapper.insert(user); // MyBatis 把新生成的主键回填至 user.id
        return user;
    }

    public User update(Long id, UserForm form) {
        User user = form.toUser();
        user.setId(id);
        if (mapper.update(user) == 0) throw new UserNotFound();
        return user;
    }

    public void delete(Long id) {
        if (mapper.delete(id) == 0) throw new UserNotFound();
    }
}

class UserNotFound extends RuntimeException {}

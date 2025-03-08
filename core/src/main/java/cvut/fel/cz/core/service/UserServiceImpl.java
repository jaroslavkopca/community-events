package cvut.fel.cz.core.service;

import cvut.fel.cz.core.DTO.UserDTO;
import cvut.fel.cz.core.mapper.UserMapper;
import cvut.fel.cz.core.model.User;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Override
    public UserDTO registerUser(String username) {
        User user = new User();
        user.setUsername("foo");
        user.setEmail("foobar@com.cz");
        UserDTO userDTO = userMapper.toDTO(user, UserDTO.class);
        System.out.println(userDTO);
        return userDTO;
    }

    @Override
    public void deleteUser(Long userId) {

    }
}

package cvut.fel.cz.core.controller;

import cvut.fel.cz.core.DTO.EventDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @PostMapping("/login")
    public void login(@RequestBody EventDTO eventDTO) {
        System.out.println("pes");
    }

    @PostMapping("/google-login")
    public void googleLogin(@RequestParam String tokenId) {
        System.out.println("google");
    }
}

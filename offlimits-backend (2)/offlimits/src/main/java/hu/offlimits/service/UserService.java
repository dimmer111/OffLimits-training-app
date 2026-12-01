package hu.offlimits.service;

import hu.offlimits.dto.response.UserResponse;
import hu.offlimits.exception.BadRequestException;
import hu.offlimits.exception.ResourceNotFoundException;
import hu.offlimits.repository.AdminRepository;
import hu.offlimits.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Admin panel: felhasználók listázása, letiltása, törlése. */
@Service
public class UserService {
    private final UserRepository users;
    private final AdminRepository admins;

    public UserService(UserRepository users, AdminRepository admins) {
        this.users = users;
        this.admins = admins;
    }

    public List<UserResponse> listAll() {
        List<UserResponse> out = new ArrayList<>();
        admins.findAll().forEach(a -> out.add(UserResponse.of(a, 0)));
        Map<Long, Integer> counts = users.workoutCounts();
        users.findAll().forEach(u -> out.add(UserResponse.of(u, counts.getOrDefault(u.id(), 0))));
        return out;
    }

    public void setActive(long id, Boolean active) {
        if (active == null) throw new BadRequestException("Missing 'active'.");
        if (users.setActive(id, active) == 0) throw new ResourceNotFoundException("User not found.");
    }

    public void delete(long id) {
        if (users.delete(id) == 0) throw new ResourceNotFoundException("User not found.");
    }
}

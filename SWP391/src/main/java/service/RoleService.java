package service;

import dao.RoleDAO;
import model.Role;

import java.util.List;

public class RoleService {
    private final RoleDAO roleDAO;

    public RoleService() {
        this.roleDAO = new RoleDAO();
    }

    public List<Role> getAllRoles() {
        return roleDAO.findAll();
    }

}

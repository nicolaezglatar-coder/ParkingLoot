package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.entities.User;
import com.parking.parkinglot.entities.UserGroup;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class UsersBean {
    private static final Logger LOG = Logger.getLogger(UsersBean.class.getName());

    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;

    @Inject
    private PasswordBean passwordBean;

    public List<UserDto> findAllUsers() {
        LOG.info("findAllUsers");
        try {
            TypedQuery<User> typedQuery = entityManager.createQuery("SELECT u FROM User u", User.class);
            List<User> users = typedQuery.getResultList();
            List<UserDto> result = new ArrayList<>(users.size());
            for (User user : users) {
                result.add(new UserDto(user.getId(), user.getUsername(), user.getEmail()));
            }
            return result;
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    public boolean isUsernameOrEmailInUse(String username, String email) {
        return entityManager.createQuery(
                        "SELECT COUNT(u) FROM User u WHERE u.username = :username OR u.email = :email", Long.class)
                .setParameter("username", username)
                .setParameter("email", email)
                .getSingleResult() > 0;
    }

    public void createUser(String username, String email, String password, Collection<String> groups) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordBean.convertToSha256(password));
        entityManager.persist(user);

        for (String group : groups) {
            entityManager.persist(new UserGroup(username, group));
        }
    }
}

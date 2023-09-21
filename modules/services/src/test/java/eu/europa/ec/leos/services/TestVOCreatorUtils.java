package eu.europa.ec.leos.services;

import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TestVOCreatorUtils {

    public static User getJohnTestUser() {
        return getTestUser("John", "SMITH", "smithj", "Ext");
    }

    public static User getJaneDigitUser() {
        return getTestUser("jane", "", "jane", "DIGIT");
    }


    public static User getJaneTestUser() {
        return getTestUser("jane", "demo", "jane", "Ext");
    }

    public static User getTestUser(String firstName, String lastName, String userLogin, String organizationName) {
        List<Entity> entities = new ArrayList<Entity>();
        entities.add(new Entity("1", "A1", organizationName));
        Role role = new Role("ADMIN", "");
        Set<Role> roles = new HashSet<>();
        roles.add(role);
        Subgroup subgroup = new Subgroup("1", "'SEC", "SEC Desc");
        List<Subgroup> subgroups = new ArrayList<>();
        subgroups.add(subgroup);

        User user1 = new User(1l, userLogin,  firstName, lastName, firstName +"@gmail.com", entities, roles, subgroups);
        return user1;
    }
}

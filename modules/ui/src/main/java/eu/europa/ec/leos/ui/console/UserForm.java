package eu.europa.ec.leos.ui.console;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.vaadin.data.Binder;
import com.vaadin.event.ShortcutAction.KeyCode;
import com.vaadin.ui.*;
import com.vaadin.ui.themes.ValoTheme;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.services.user.UserService;
import org.springframework.stereotype.Component;
import org.vaadin.dialogs.ConfirmDialog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserForm extends FormLayout {

    private TextField login = new TextField("User Login");
    private TextField firstName = new TextField("First Name");
    private TextField lastName = new TextField("Last Name");
    private TextField email = new TextField("Email");
    private ComboBox<Entity> countryAuthorityComboBox = new ComboBox<>("Country/Authority");
    private CheckBoxGroup<String> roleCheckBoxGroup;
    private CheckBoxGroup<String> subgroupCheckBoxGroup;
    private Button save = new Button("Save");
    private Button delete = new Button("Delete");

    private UserService service;
    private User user;
    private AdministrativeConsoleWindow administrativeConsoleWindow;
    private Binder<User> binder = new Binder<>(User.class);
    private Set<String> selectedRoleOptions;
    private Set<String> selectedSubgroupOptions;
    private Entity selectedEntityOptions;
    private Set<Role> allRoles;
    private Set<Subgroup> allSubgroups;
    private Set<Entity> allEntities;

    public UserForm(AdministrativeConsoleWindow administrativeConsoleWindow, UserService service) {
        this.administrativeConsoleWindow = administrativeConsoleWindow;
        this.service = service;

        setSizeUndefined();

        firstName.setWidth("200px");
        lastName.setWidth("200px");
        email.setWidth("300px");

        countryComponent();
        roleComponent();
        subgroupComponent();

        HorizontalLayout buttons = new HorizontalLayout(save, delete);
        addComponents(firstName, lastName, login, email, countryAuthorityComboBox, roleCheckBoxGroup,
                subgroupCheckBoxGroup, buttons);

        save.setStyleName(ValoTheme.BUTTON_PRIMARY);
        save.setClickShortcut(KeyCode.ENTER);

        binder.bindInstanceFields(this);

        save.addClickListener(event -> {
            try {
                if (login.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                    Notification.show("Fill in the required fields.", Notification.Type.ERROR_MESSAGE);
                } else {
                    this.saveUser(selectedEntityOptions, selectedRoleOptions, selectedSubgroupOptions);
                }
            } catch (JsonProcessingException ex) {
                throw new RuntimeException(ex);
            }
        });

        delete.addClickListener(event -> {
            ConfirmDialog.show(UI.getCurrent(), "Confirm Delete", "Are you sure you want to delete the user " + this.user.getLogin() + " ?",
                    "Delete", "Cancel", new ConfirmDialog.Listener() {
                        @Override
                        public void onClose(ConfirmDialog dialog) {
                            if (dialog.isConfirmed()) {
                                try {
                                    this.delete(selectedRoleOptions);
                                } catch (JsonProcessingException e) {
                                    throw new RuntimeException(e);
                                }
                                Notification.show("User deleted!");
                            } else {
                                Notification.show("Delete cancelled!");
                            }
                        }

                        private void delete(Set<String> selectedOptions) throws JsonProcessingException {
                            removeUserRole(selectedOptions);
                            service.delete(user);
                            administrativeConsoleWindow.updateList();
                            setVisible(false);
                        }
                    });

        });
    }

    private void countryComponent() {
        countryAuthorityComboBox.setWidth("200px");
        allEntities = getAllEntities();
        countryAuthorityComboBox.setItems(allEntities.stream().collect(Collectors.toSet()));
        countryAuthorityComboBox.setItemCaptionGenerator(Entity::getName);

        countryAuthorityComboBox.addValueChangeListener(event -> {
            selectedEntityOptions = event.getValue();
        });
    }

    private void roleComponent() {
        allRoles = getRoles();
        if (allRoles != null && !allRoles.isEmpty())
            allRoles.add(new Role("USER", "Default USER role"));

        roleCheckBoxGroup = new CheckBoxGroup<>("Roles");
        roleCheckBoxGroup.setItems(allRoles.stream().map(role -> role.getRole()).sorted());
        roleCheckBoxGroup.setItemEnabledProvider(item -> !item.equals("USER"));

        roleCheckBoxGroup.addValueChangeListener(event -> {
            selectedRoleOptions = event.getValue();
        });
    }

    private void subgroupComponent() {
        allSubgroups = getSubgroup();

        subgroupCheckBoxGroup = new CheckBoxGroup<>("Subgroups");
        subgroupCheckBoxGroup.setItems(allSubgroups.stream().map(role -> role.getName()).sorted());

        subgroupCheckBoxGroup.addValueChangeListener(event -> {
            selectedSubgroupOptions = event.getValue();
        });
    }

    public void setUser(User user) {
        this.user = user;

        for (Entity entity : user.getEntities()) {
            countryAuthorityComboBox.setValue(entity);
        }

        roleCheckBoxGroup.deselectAll();
        for (Role role : user.getRoles()) {
            roleCheckBoxGroup.select(role.getRole());
        }

        subgroupCheckBoxGroup.deselectAll();
        for (Subgroup subgroup : user.getSubgroups()) {
            subgroupCheckBoxGroup.select(subgroup.getName());
        }

        binder.forField(login)
                .asRequired("Login cannot be empty")
                .bind(User::getLogin, User::setLogin);

        binder.forField(firstName)
                .asRequired("First Name cannot be empty")
                .bind(User::getFirstName, User::setFirstName);

        binder.forField(lastName)
                .asRequired("Last Name cannot be empty")
                .bind(User::getLastName, User::setLastName);

        binder.forField(email)
                .asRequired("Email must be filled in!")
                .bind(User::getEmail, User::setEmail);

        binder.setBean(user);

        delete.setVisible(user.isPersisted());
        setVisible(true);
        firstName.selectAll();
    }

    private void saveUser(Entity selectedEntityOptions,
                          Set<String> selectedRoleOptions, Set<String> selectedSubgroupOptions) throws JsonProcessingException {
        removeUserRole(selectedRoleOptions);
        loadSubgroups(selectedSubgroupOptions);
        List<Entity> entities = new ArrayList<>();
        entities.add(selectedEntityOptions);
        user.setFirstName(firstName.getValue());
        user.setLastName(lastName.getValue());
        user.setEmail(email.getValue());
        user.setEntities(entities);
        service.save(user);
        administrativeConsoleWindow.updateList();
        setVisible(false);
    }

    private void loadSubgroups(Set<String> selectedSubgroupOptions) {
        List<Subgroup> subgroups = new ArrayList<>();
        if (selectedSubgroupOptions != null) {
            for (String s : selectedSubgroupOptions) {
                Subgroup subgroup = service.searchSubgroupsByName(s).stream().findFirst().get();
                subgroups.add(subgroup);
            }
        }
        user.setSubgroups(subgroups);
    }

    private Set<Role> getRoles() {
        return service.getRoles();
    }

    private Set<Subgroup> getSubgroup() {
        return service.getSubgroups();
    }

    private Set<Entity> getAllEntities() {
        return service.getEntities();
    }

    private void removeUserRole(Set<String> selectedRoleOptions) {
        Set<String> persistWithoutUserRole = selectedRoleOptions.stream()
                .filter(e -> !e.equals("USER"))
                .collect(Collectors.toSet());

        Set<Role> rolesEntities = new HashSet<>();

        if (persistWithoutUserRole != null) {
            rolesEntities = persistWithoutUserRole.stream().map(Role::new).collect(Collectors.toSet());
        } else rolesEntities.add(new Role("", ""));

        user.setRoles(rolesEntities);
    }

    protected void setEnabledDeleteButton(boolean status) {
        delete.setEnabled(status);
    }

    protected void setEnabledLogin(boolean status) {
        login.setEnabled(status);
    }
}
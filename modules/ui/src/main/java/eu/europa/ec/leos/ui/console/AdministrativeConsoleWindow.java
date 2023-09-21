package eu.europa.ec.leos.ui.console;

import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.ValueChangeMode;
import com.vaadin.ui.*;
import com.vaadin.ui.themes.ValoTheme;
import eu.europa.ec.leos.model.user.Entity;
import eu.europa.ec.leos.model.user.Role;
import eu.europa.ec.leos.model.user.Subgroup;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.services.user.UserService;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class AdministrativeConsoleWindow extends Window {

    private static final long serialVersionUID = 1L;

    private UserService userService;
    private Grid<User> grid = new Grid<>(User.class);
    private TextField filterText = new TextField();
    private UserForm form;

    public AdministrativeConsoleWindow(UserService userService) {
        super("Administrative Console"); // Set window caption
        center();

        this.userService = userService;
        this.form = new UserForm(this, this.userService);

        // User Grid
        final VerticalLayout layout = new VerticalLayout();

        filterText.setPlaceholder("filter by name...");
        filterText.addValueChangeListener(e -> updateList());
        filterText.setValueChangeMode(ValueChangeMode.LAZY);

        Button clearFilterTextBtn = new Button(FontAwesome.TIMES);
        clearFilterTextBtn.setDescription("Clear the current filter");
        clearFilterTextBtn.addClickListener(e -> filterText.clear());

        CssLayout filtering = new CssLayout();
        filtering.addComponents(filterText, clearFilterTextBtn);
        filtering.setStyleName(ValoTheme.LAYOUT_COMPONENT_GROUP);

        Button addCustomerBtn = new Button("+ add user");
        addCustomerBtn.addClickListener(e -> {
            form.setEnabledDeleteButton(false);
            form.setEnabledLogin(true);
            grid.asSingleSelect().clear();
            Long id = Long.valueOf(userService.searchUsersByKey("").size());
            List<Entity> entities = new ArrayList<>();
            Set<Role> roles = new HashSet<>();
            roles.add(new Role("USER", "Default USER role"));
            List<Subgroup> subgroups = new ArrayList<>();
            User user = new User(id, "", "", "", "", entities, roles, subgroups);
            form.setUser(user);
        });

        HorizontalLayout toolbar = new HorizontalLayout(filtering, addCustomerBtn);

        grid.setColumns("firstName", "lastName", "login", "email");

        HorizontalLayout main = new HorizontalLayout(grid, form);
        main.setSizeFull();
        grid.setSizeFull();
        grid.setHeight("720px");
        main.setExpandRatio(grid, 1);

        layout.addComponents(toolbar, main);

        // fetch list of Users from service and assign it to Grid
        updateList();

        form.setVisible(false);
        form.setWidth("500px");

        grid.asSingleSelect().addValueChangeListener(event -> {
            if (event.getValue() == null) {
                form.setVisible(false);
            } else {
                form.setEnabledDeleteButton(true);
                form.setEnabledLogin(false);
                form.setUser(event.getValue());
            }
        });

        // Center it in the browser window
        super.setResizable(true);
        super.setWidth("1400px");
        super.setHeight("800px");
        super.setModal(true);

        // Center it in the browser window
        super.center();

        setContent(layout);
    }

    public void updateList() {
        List<User> users = userService.searchUsersByKey(filterText.getValue());
        grid.setItems(users);
    }
}

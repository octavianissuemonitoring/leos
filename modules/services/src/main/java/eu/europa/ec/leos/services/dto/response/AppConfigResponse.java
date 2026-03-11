/*
 * Copyright 2024 European Union
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 *     https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and limitations under the Licence.
 */
package eu.europa.ec.leos.services.dto.response;

import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.LeosPermission;
import eu.europa.ec.leos.vo.light.Profile;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Setter
@Getter
public class AppConfigResponse {

    private String mappingUrl;
    private boolean implicitSaveAndClose;
    private String spellCheckerName;
    private String spellCheckerServiceUrl;
    private String spellCheckerSourceUrl;
    private boolean searchAndReplaceEnabled;
    private boolean sendForRevisionEnabled;
    private boolean coverPageSeparated;
    private String supportDocumentCatalogKey;
    private boolean supportDocumentEnabled;
    private Map<String, Set<LeosPermission>> permissionsMap;
    private Profile profile;
    private User user;
    private String contextRole;
    private String headerTitle;
    private String headerPath;
    private String annotateAuthority;
    private String annotateClientUrl;
    private String annotateHostUrl;
    private String annotateJwtIssuerClientId;
    private String annotatePopupDefaultStatus;
    private boolean collectionCloseButtonEnabled;
    private boolean aiFeatureActive;
    private String aiHost;
    private String aiClientUrl;
    private String aiSidebarUrl;

    private boolean showRevisionEnabled;
    private boolean leosSwitchLevelArticle;
    private int searchOnMinimumCharacter;
    private int maxSearchLimit;
    private boolean repetitiveActsEnabled;
    private boolean linguisticVersionsEnabled;
    private List<String> languages;

    public User getUser() {
        return user;
    }

    public Profile getProfile() {
        return profile;
    }
}

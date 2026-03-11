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
package eu.europa.ec.leos.services.api;

import eu.europa.ec.leos.i18n.MessageHelper;
import eu.europa.ec.leos.model.user.User;
import eu.europa.ec.leos.security.LeosPermission;
import eu.europa.ec.leos.security.LeosPermissionAuthorityMapHelper;
import eu.europa.ec.leos.security.SecurityContext;
import eu.europa.ec.leos.security.TokenService;
import eu.europa.ec.leos.services.dto.response.AppConfigResponse;
import eu.europa.ec.leos.services.structure.lang.LanguageGroupService;
import eu.europa.ec.leos.services.structure.profile.ProfileService;
import eu.europa.ec.leos.services.utils.HttpUtils;
import eu.europa.ec.leos.vo.light.Profile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

@Service
public class ConfigServiceImpl implements ConfigService {

    private final Properties applicationProperties;
    private final Properties integrationProperties;
    private final SecurityContext securityContext;
    private final LeosPermissionAuthorityMapHelper authorityMapHelper;
    private final MessageHelper messageHelper;
    private final ProfileService profileService;
    private final TokenService tokenService;
    private final LanguageGroupService languageGroupService;
    @Value("${leos.api.jwt.auth.client.decision.id}")
    private String decisionClientId;

    @Autowired
    public ConfigServiceImpl(@Qualifier("applicationProperties") Properties applicationProperties, @Qualifier("integrationProperties") Properties integrationProperties, SecurityContext securityContext, LeosPermissionAuthorityMapHelper authorityMapHelper,
                             MessageHelper messageHelper, ProfileService profileService,
                             TokenService tokenService, LanguageGroupService languageGroupService) {
        this.applicationProperties = applicationProperties;
        this.integrationProperties = integrationProperties;
        this.securityContext = securityContext;
        this.authorityMapHelper = authorityMapHelper;
        this.messageHelper = messageHelper;
        this.profileService = profileService;
        this.tokenService = tokenService;
        this.languageGroupService = languageGroupService;
    }

    @Override
    public AppConfigResponse getApplicationConfig(String authHeader) {
        AppConfigResponse appConfigResponse = new AppConfigResponse();

        String remoteClientSystemID = HttpUtils.extractSystemClientIdFromAuthorizationHeader(authHeader)
                .orElse(null);

        //load language map
        languageGroupService.getLanguageMap();

        List<String> languages = languageGroupService.getLanguageList();
        String mappingUrl = applicationProperties.getProperty("leos.mapping.url");
        boolean implicitSaveEnabled = Boolean.parseBoolean(applicationProperties.getProperty("implicitSaveAndClose.enabled"));
        String spellCheckerName = integrationProperties.getProperty("leos.spell.checker");
        String spellCheckServiceUrl = integrationProperties.getProperty("leos.spell.checker.service.url");
        String spellCheckSourceUrl = integrationProperties.getProperty("leos.spell.checker.source.url");
        boolean searchAndReplaceEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.searchAndReplace.enabled"));
        boolean sendForRevisionEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.sendForRevision.enabled"));
        boolean coverPageSeparated = Boolean.parseBoolean(applicationProperties.getProperty("leos.coverpage.separated"));
        String supportDocumentCatalogKey = applicationProperties.getProperty("leos.supporting.documents.catalog.key");
        boolean supportDocumentEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.supporting.documents.enable"));
        Map<String, Set<LeosPermission>> permissionsMap = authorityMapHelper.getPermissionsMap();
        String headerTitle = messageHelper.getMessage("leos.ui.header.title");
        String annotateAuthority = applicationProperties.getProperty("annotate.authority");
        String annotateClientUrl = applicationProperties.getProperty("annotate.client.url");
        String annotateHostUrl = applicationProperties.getProperty("annotate.server.url");
        String annotateJwtIssuerClientId = applicationProperties.getProperty("annotate.jwt.issuer.client.id");
        String annotatePopupDefaultStatus = applicationProperties.getProperty("annotate.popup.default.status");
        boolean collectionCloseButtonEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.collection.close.button.enabled"));
        boolean showRevisionEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.view.revision.milestone"));
        String contextRole = null;
        Profile profile = null;
        boolean leosSwitchLevelArticle = Boolean.parseBoolean(applicationProperties.getProperty("leos.switch.level.article"));
        boolean aiFeatureActive = Boolean.parseBoolean(applicationProperties.getProperty("leos.ai.enabled"));
        int minSearchChar = Integer.parseInt(applicationProperties.getProperty("leos.search.on.minimum.characters"));
        int maxSearchLimit = Integer.parseInt(applicationProperties.getProperty("leos.maximum.search.limit"));
        boolean repetitiveActsEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.repetitive.acts.enabled"));
        boolean linguisticVersionsEnabled = Boolean.parseBoolean(applicationProperties.getProperty("leos.custom.template.linguistic.versions.enabled"));
        String aiClientUrl = applicationProperties.getProperty("leos.ai.client.url");
        String aiSidebartUrl = applicationProperties.getProperty("leos.ai.sidebar.url");
        String aiHost = applicationProperties.getProperty("leos.ai.host");

        appConfigResponse.setMappingUrl(mappingUrl);
        appConfigResponse.setImplicitSaveAndClose(implicitSaveEnabled);
        appConfigResponse.setSpellCheckerName(spellCheckerName);
        appConfigResponse.setSpellCheckerServiceUrl(spellCheckServiceUrl);
        appConfigResponse.setSpellCheckerSourceUrl(spellCheckSourceUrl);
        appConfigResponse.setSearchAndReplaceEnabled(searchAndReplaceEnabled);
        appConfigResponse.setSendForRevisionEnabled(sendForRevisionEnabled);
        appConfigResponse.setCoverPageSeparated(coverPageSeparated);
        appConfigResponse.setSupportDocumentCatalogKey(supportDocumentCatalogKey);
        appConfigResponse.setSupportDocumentEnabled(supportDocumentEnabled);
        appConfigResponse.setPermissionsMap(permissionsMap);
        appConfigResponse.setAiHost(aiHost);
        appConfigResponse.setAiClientUrl(aiClientUrl);
        appConfigResponse.setAiSidebarUrl(aiSidebartUrl);
        User user = securityContext.getUser();
        boolean isGreffeUser = user.getEntities().stream().filter(entity -> entity.getOrganizationName().equals("GREFFE")).findAny().isPresent();
        user.setGreffeUser((remoteClientSystemID != null && remoteClientSystemID.equals(decisionClientId))
                || isGreffeUser);
        appConfigResponse.setUser(user);
        appConfigResponse.setHeaderTitle(headerTitle);
        appConfigResponse.setAnnotateAuthority(annotateAuthority);
        appConfigResponse.setAnnotateClientUrl(annotateClientUrl);
        appConfigResponse.setAnnotateHostUrl(annotateHostUrl);
        appConfigResponse.setAnnotateJwtIssuerClientId(annotateJwtIssuerClientId);
        appConfigResponse.setAnnotatePopupDefaultStatus(annotatePopupDefaultStatus);
        appConfigResponse.setCollectionCloseButtonEnabled(collectionCloseButtonEnabled);
        appConfigResponse.setShowRevisionEnabled(showRevisionEnabled);
        appConfigResponse.setContextRole(contextRole);
        appConfigResponse.setProfile(profile);
        appConfigResponse.setLeosSwitchLevelArticle(leosSwitchLevelArticle);
        appConfigResponse.setSearchOnMinimumCharacter(minSearchChar);
        appConfigResponse.setMaxSearchLimit(maxSearchLimit);
        appConfigResponse.setRepetitiveActsEnabled(repetitiveActsEnabled);
        appConfigResponse.setLinguisticVersionsEnabled(linguisticVersionsEnabled);
        appConfigResponse.setLanguages(languages);
        appConfigResponse.setAiFeatureActive(aiFeatureActive);

        return appConfigResponse;
    }
}

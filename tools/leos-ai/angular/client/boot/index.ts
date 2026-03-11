import { bootLeosAIApp } from './boot';
import { jsonConfigsFrom } from '../../shared/config/json-config';
import { ILeosAIJsonConfig } from "../../shared/models/config.model";

(function() {
    const jsonConfig: ILeosAIJsonConfig = jsonConfigsFrom(window.document);

    bootLeosAIApp(window.document, {
        assetRoot: jsonConfig.assetRoot,
        leosAIApp: {
            url: jsonConfig.sidebarAppUrl,
            id: jsonConfig.sidebarAppId
        },
        manifest: {}
    });
})();
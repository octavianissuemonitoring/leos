import {ILeosAIJsonConfig} from "../../shared/models/config.model";
import {jsonConfigsFrom} from "../../shared/config/json-config";
import LeosAi from "../leos-ai/leos-ai";

interface LeosAIApp {
    url?: string;
    id?: string;
}

export interface BootSettingsManifest {
  [property: string]: string;
}

export interface BootSettings {
    assetRoot?: string;
    manifest?: BootSettingsManifest;
    leosAIApp?: LeosAIApp;
}

export function bootLeosAIApp(_document: Document, settings: BootSettings = {}): void {
  var config: ILeosAIJsonConfig = jsonConfigsFrom(window.document);

  const leosAI = new LeosAi(document.body, config);
}

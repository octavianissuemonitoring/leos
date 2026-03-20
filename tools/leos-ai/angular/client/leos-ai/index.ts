import { jsonConfigsFrom } from '../../shared/config/json-config';
import { ILeosAIJsonConfig } from "../../shared/models/config.model";
import LeosAi from "./leos-ai";

function initLeosAIModule() {
  var config: ILeosAIJsonConfig = jsonConfigsFrom(window.document);

  const leosAI = new LeosAi(document.body, config);
}

initLeosAIModule();
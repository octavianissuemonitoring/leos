import {ILeosAIJsonConfig} from "../../shared/models/config.model";
import {FrameBridge} from "./util/frameBridge";
import ExtAiBridge from "./util/ext-ai-bridge";

export class Message {
  type: string | undefined;
  data: string | undefined;
}

export default class LeosAi {
  private frameBridge = new FrameBridge();
  private extAIBridge: ExtAiBridge;

  constructor(element: Element, config: ILeosAIJsonConfig) {
    this.extAIBridge = new ExtAiBridge(config.docContainer, this.frameBridge, config);
    this.frameBridge.listenForMessages(<string>config.rpcAllowedOrigin).subscribe((message: Message) => {
      if (message.type === 'getConfig') {
        console.log('AI Message received' + message);
        this.frameBridge.sendMessage({type: 'config', data: config }, <string>config.rpcAllowedOrigin, config);
      }
    });
  }
};

import {FrameBridge} from "./frameBridge";
import {ILeosAIJsonConfig} from "../../../shared/models/config.model";
import {Message} from "../leos-ai";

const REQUEST_TYPES = ['SecurityToken',
    'Document',
    'Select',
    'ListCollaborators'];

export default class ExtAiBridge {
    readonly callbackManager: Object;
    readonly aiBridge: any;
    readonly crossframe: FrameBridge;

    constructor(docContainerId: any, crossframe: FrameBridge, config: ILeosAIJsonConfig) {
        this.callbackManager = {};
        this.crossframe = crossframe;
        let docContainerElt = document.querySelector(docContainerId) as any;
        let self = this;
        if (docContainerElt) {
            if (!docContainerElt.aiBridge) {
                docContainerElt.aiBridge = {};
            }
            this.aiBridge = docContainerElt.aiBridge;
            if ((this.crossframe != null) && (this.aiBridge != null)) {
                for (const requestType of REQUEST_TYPES) {
                    if (this.aiBridge[`request${requestType}`] && (typeof this.aiBridge[`request${requestType}`] === 'function')) {
                        // Add handler on ai bridge to let leos application responds
                        this.aiBridge[`response${requestType}`] = function (data: any) {
                            console.log(`Received message from host for request ${requestType}`);
                            self.crossframe.sendMessage({type: `response${requestType}`, data: data}, <string>config.rpcAllowedOrigin, config);
                        };
                    }
                }
                this.crossframe.listenForMessages(<string>config.rpcAllowedOrigin).subscribe((message: Message) => {
                    for (const requestType of REQUEST_TYPES) {
                        if (message.type === `request${requestType}`) {
                            console.log('AI Message received' + message);
                            if (this.aiBridge[`request${requestType}`] && (typeof this.aiBridge[`request${requestType}`] === 'function')) {
                                this.aiBridge[`request${requestType}`](message.data);
                            }
                        }
                    }
                });
            }
        }
    }
};


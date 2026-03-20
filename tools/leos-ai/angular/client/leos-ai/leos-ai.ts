import {ILeosAIJsonConfig} from "../../shared/models/config.model";
import {FrameBridge} from "./util/frameBridge";
import ExtAiBridge from "./util/ext-ai-bridge";
import {Classification} from "../../shared/models/classifications.models";

export class Message {
  type: string | undefined;
  data: unknown | undefined;
}

type ExtendedElement = Element & { offsetLeft: number, offsetTop: number, offsetHeight: number };

export default class LeosAi {
  private frameBridge = new FrameBridge();
  private extAIBridge: ExtAiBridge;
  private classifications: Classification[] = [];
  private container: Element | null | undefined;
  private config: ILeosAIJsonConfig;

  private aiCanvas: HTMLCanvasElement | null = null;

  constructor(element: Element, config: ILeosAIJsonConfig) {
    this.config = config;
    this.extAIBridge = new ExtAiBridge(config.docContainer, this.frameBridge, config);

    this.frameBridge.listenForMessages(<string>config.rpcAllowedOrigin).subscribe((message: Message) => {
      if (message.type === 'getConfig') {
        console.log('AI Message received' + message);
        this.frameBridge.sendMessage({type: 'config', data: config }, <string>config.rpcAllowedOrigin, config);
        this.setupIntersectionObserver();
      } else if (message.type === 'scroll') {
        console.log('AI Message received' + message);
        let scrollStarted = message.data as boolean;
        if (scrollStarted) {
          this.clearAnnotationLinkLines();
        }
      } else if (message.type === 'classifications') {
        console.log('AI Message received' + message);
        this.classifications = message.data as Classification[];
        if (this.classifications && this.classifications.length > 0 && this.container) {
          this.setupCanvas(this.container);
          this.drawGuideLines();
        }
      } else if (message.type === 'select') {
        console.log('AI Message received' + message);
        let data = message.data as { classification: Classification, classifications: Classification[] };
        if (data && data.classifications) {
          if (data.classification) {
            let classification = data.classification as Classification;
            this.extAIBridge.aiBridge.requestSelect(classification.legal_provision_eId);
          }
          this.classifications = data.classifications as Classification[];
          if (this.classifications.length > 0 && this.container) {
            this.setupCanvas(this.container);
            this.drawGuideLines();
          }
        }
      }
    });
    let self = this;
    if (config.docContainer) {
      this.container = document.querySelector(config.docContainer);
      if (this.container) {
        this.container.addEventListener('scroll', () => self.onClientScroll());
        this.setupCanvas(this.container);
      }
    }
  }

  onClientScroll() {
    this.setupCanvas(this.container!);
    this.drawGuideLines();
  }

  private setupCanvas(container: Element): void {
    const canvasWidth = container.ownerDocument?.defaultView?.innerWidth || 0;
    const canvasHeight = container.ownerDocument?.defaultView?.innerHeight || 0;
    if (!this.aiCanvas) {
      this.aiCanvas = Object.assign(container.ownerDocument.createElement('canvas'), {
        id: 'aiCanvas',
        className: 'leos-ai-guideline-canvas',
      });
      $(this.aiCanvas).appendTo(document.body);
    }
    this.aiCanvas.width = canvasWidth;
    this.aiCanvas.height = canvasHeight;

    const context = this.aiCanvas.getContext('2d')!;
    context.setLineDash([5,5]);
    context.lineWidth = 3;
    //context.strokeStyle='#FDD7DF'; //default color
    context.strokeStyle='grey';
  }


  private clearAnnotationLinkLines(): void {
    if (this.aiCanvas) {
      const ctx = this.aiCanvas.getContext('2d');
      ctx?.clearRect(0, 0, this.aiCanvas.width, this.aiCanvas.height);
    }
  }

  private getAIFrame() {
    return document.getElementById(<string>this.config.sidebarContainer);
  }

  private waitForElement(selector: string): Promise<Element | null> {
    return new Promise((resolve) => {
      const observer = new MutationObserver(() => {
        const element = document.querySelector(selector);
        if (element) {
          resolve(element);
        }
      });
      observer.observe(document.body, { childList: true });
    });
  }

  private setupIntersectionObserver() {
    let self = this;
    var observer = new IntersectionObserver(function (entries) {
      if (!entries[0].isIntersecting) {
        self.clearAnnotationLinkLines();
      } else {
        self.setupCanvas(self.container as Element);
        self.drawGuideLines();
      }
    });

    observer.observe(this.getAIFrame() as Element);
  }

  private hasZeroRectSize(element?: Element | null): boolean {
    if (!element) return true;
    if (element.getBoundingClientRect().width > 0) return false;
    return element.getBoundingClientRect().height == 0;
  }

  private getEndOfPageHorzCoordinates() {
    const aiFrame = this.getAIFrame();
    if (aiFrame && this.container) {
      let docChild: Element | null = this.container!.querySelector('doc :first-child, bill :first-child, documentcollection :first-child, akomantoso' +
          ' :first-child');
      if (this.hasZeroRectSize(docChild || undefined)) {
        docChild = this.container!.querySelector('doc mainbody, bill mainbody, documentcollection mainbody, coverpage');
      }
      const endOfDocCoordinates = !this.hasZeroRectSize(docChild) ? (docChild!.getBoundingClientRect().right - 20) : 0.0;
      const aiFrameLeftOffset = aiFrame.offsetParent ? aiFrame.offsetParent!.getBoundingClientRect().left - 20
          : aiFrame.getBoundingClientRect().left - 20;
      return Math.min(endOfDocCoordinates, aiFrameLeftOffset);
    }
    return 0;
  }

  private configCanvasContextForAnnotation (canvasContext: CanvasRenderingContext2D, classification: Classification): void {
    //const lineColor: string = '#FDD7DF';
    const lineColor: string = 'grey';
    canvasContext.strokeStyle = lineColor;

    //    Config line type: dashed for regular, solid for focused
    if (classification.selected) {
      canvasContext.setLineDash([]);
    } else if (classification.hover) {
      canvasContext.setLineDash([5,5]);
    }
  }

  private getScrollParent(node: Element) {
    const regex = /(auto|scroll)/;
    const parents = (_node: Element, ps: Element[]): Element[] => {
      if (_node.parentNode === null) {
        return ps;
      }
      return parents(_node.parentNode as Element, [...ps, _node as Element]);
    };

    const style = (_node: Element, prop: string): string => getComputedStyle(_node, null).getPropertyValue(prop);
    const overflow = (_node: Element): string => style(_node, 'overflow') + style(_node, 'overflow-y') + style(_node, 'overflow-x');
    const scroll = (_node: Element): boolean => regex.test(overflow(_node));

    const scrollParent = (_node: Element): Element | undefined => {
      /* eslint-disable consistent-return */
      if (!(_node instanceof HTMLElement || _node instanceof SVGElement)) {
        return;
      }

      const ps = parents(_node.parentNode as Element, []);

      for (let i = 0; i < ps.length; i += 1) {
        if (scroll(ps[i])) {
          return ps[i];
        }
      }

      return document.scrollingElement || document.documentElement;
      /* eslint-enable consistent-return */
    };

    return scrollParent(node);
  }

  drawGuideLines() {
    this.clearAnnotationLinkLines();
    const aiFrame = this.getAIFrame();

    if (this.aiCanvas && aiFrame) {
      const context: CanvasRenderingContext2D = this.aiCanvas.getContext('2d')!;
      const AIFrameOffset = (!aiFrame.offsetParent ? aiFrame : aiFrame.offsetParent) as ExtendedElement;
      const endOfPageHorzCoords = this.getEndOfPageHorzCoordinates();
      const lineDrawControl: any = {}; //control object used to limit to one guide line annotations composed by more than one lines of text

      //    get all classifications anchors
      const classifications = this.classifications;
      if (classifications && (classifications.length > 0)) {
        for (let classification of classifications) {
          const provisionInDoc = this.container!.querySelector(`#${classification.legal_provision_eId}`)
          const drawControlTag = `provision-${classification.id}`;
          if (!lineDrawControl[drawControlTag] && provisionInDoc && (classification.hover || classification.selected)) {
            lineDrawControl[drawControlTag] = true;
            this.configCanvasContextForAnnotation(context, classification);
            //        select the correct annotation that relates to the current highlight in the loop
            const provisionCoordinate = classification.coordinates;
            if (provisionCoordinate) {
              const provisionContainer = this.getScrollParent(provisionInDoc);
              const provisionContainerRect = provisionContainer!.getBoundingClientRect()!;
              const docViewportTopLimit = provisionContainerRect.top;
              const docViewportBottomLimit = provisionContainerRect.bottom;
              const provisionRect = provisionInDoc.getBoundingClientRect();
              const iframeRect = AIFrameOffset.getBoundingClientRect();
              const anchorEndpointTop = provisionCoordinate.y + iframeRect.top;
              //          provision is visible on the viewport
              const anchorInViewport = (provisionRect.top >= (docViewportTopLimit + 5)) &&
                  (provisionRect.top <= docViewportBottomLimit) &&
                  (provisionRect.right >= provisionContainerRect.left) &&
                  (provisionRect.right <= provisionContainerRect.right);
              //          the classification on the sidebar is on the viewport
              const anchorEndpointInViewport = (anchorEndpointTop >= (iframeRect.top + 180)) &&
                  (anchorEndpointTop <= (iframeRect.bottom - 15));
              //TODO Check fail (anchorInViewport). Guide lines are not drawn
              if (anchorInViewport && anchorEndpointInViewport) {
                const fromLeft = provisionRect.right - 5;
                const fromTop = provisionRect.top;
                const toLeft = provisionCoordinate.x - 16 + iframeRect.x;
                this._drawGuidLine(context, provisionRect, endOfPageHorzCoords, fromLeft, fromTop, toLeft, anchorEndpointTop);
              }
            }
          }
        }
      }
    }
  }

  private _drawGuidLine(canvasContext: CanvasRenderingContext2D, provisionRect: DOMRect, endOfPageHorzCoords: number, fromLeft: number, fromTop: number, toLeft: number, toTop: number): void {
    canvasContext.beginPath();
    canvasContext.moveTo(fromLeft, fromTop);
    canvasContext.lineTo(fromLeft, fromTop - 5);
    canvasContext.lineTo(endOfPageHorzCoords, fromTop - 5);
    canvasContext.lineTo(toLeft, toTop);
    canvasContext.stroke();
    canvasContext.closePath();
    canvasContext.beginPath();
    canvasContext.strokeRect(provisionRect.x, provisionRect.y, provisionRect.width, provisionRect.height);
    canvasContext.closePath();
  }
};

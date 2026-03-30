import { DocInfo } from "@shared/models/document.model";
import {Classification} from "../../../../../../../../shared/models/classifications.models";

export class HtmlUtil {
    extractEltInfoById(docInfo: DocInfo, classification: Classification): Classification {
        const parser = new DOMParser();
        const htmlDoc = parser.parseFromString(docInfo.xml.replaceAll(' xml:id=', ' id='), 'text/xml');
        if (!htmlDoc) {
            return classification;
        }
        const elt = htmlDoc.getElementById(classification.legal_provision_eId);
        if (elt) {
            if (elt.tagName.toLowerCase() === 'article') {
                const num = this.getNum(elt);
                classification.label = num;
                classification.order = Number(num.replaceAll('Article ', ''));
            } else {
                const article = elt.parentElement;
                if (article) {
                    const str = this.getNum(article);
                    const listElts = article.getElementsByTagName(elt.tagName);
                    for (let i= 1; i<=listElts.length; i++) {
                        const listElt = listElts[i-1];
                        if (listElt.id === elt.id) {
                            if (str !== '') {
                                classification.label = str + ' (' + i + ')';
                                classification.order = Number(str.replaceAll('Article ', '') + '.' + i);
                            } else {
                                classification.label = elt.tagName.toLowerCase() + ' ' + i;
                                classification.order = Number('0.' + i);
                            }
                        }
                    }
                }
            }
        }
        return classification;
    }

    getNum(elt: HTMLElement) {
        const nums = elt.getElementsByTagName("num");
        if (nums && nums.length>0) {
            return nums[0].textContent;
        } else {
            return '';
        }
    }
}

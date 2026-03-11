import { DocInfo } from "@shared/models/document.model";

export class HtmlUtil {
    extractEltInfoById(docInfo: DocInfo, id: string): string {
        const parser = new DOMParser();
        const htmlDoc = parser.parseFromString(docInfo.xml.replaceAll(' xml:id=', ' id='), 'text/xml');
        if (!htmlDoc) {
            return "";
        }
        const elt = htmlDoc.getElementById(id);
        if (elt) {
            if (elt.tagName.toLowerCase() === 'article') {
                return this.getNum(elt);
            } else {
                const article = elt.parentElement;
                if (article) {
                    const str = this.getNum(article);
                    const listElts = article.getElementsByTagName(elt.tagName);
                    for (let i= 1; i<=listElts.length; i++) {
                        const listElt = listElts[i-1];
                        if (listElt.id === elt.id) {
                            if (str !== '') {
                                return elt.tagName.toLowerCase() + ' ' + i + ' of ' + str;
                            } else {
                                return elt.tagName.toLowerCase() + ' ' + i;
                            }
                        }
                    }
                }
            }
        }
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

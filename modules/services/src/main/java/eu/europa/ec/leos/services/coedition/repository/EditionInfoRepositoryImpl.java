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
package eu.europa.ec.leos.services.coedition.repository;

import com.hazelcast.map.IMap;
import eu.europa.ec.leos.vo.coedition.CoEditionVO;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Predicate;

@Component
public class EditionInfoRepositoryImpl implements EditionInfoRepository {

    @Autowired
    private CacheManager cacheManager;

    private Cache coEditionCache;

    @PostConstruct
    public void CoEditionCacheInit() {
        coEditionCache = cacheManager.getCache("coEditionCache");
    }

    @Override
    public CoEditionVO store(CoEditionVO editionVo) {
        coEditionCache.put(editionVo.getDocumentId() + "_" + UUID.randomUUID(), editionVo);
        return editionVo;
    }

    @Override
    public CoEditionVO removeInfo(CoEditionVO editionVo) {
        IMap<String, CoEditionVO> hazelcastMap = (IMap<String, CoEditionVO>) coEditionCache.getNativeCache();

        // Now iterate and remove
        String prefix = editionVo.getDocumentId() + "_";
        List<String> keysToRemove = new ArrayList<>();
        for (Map.Entry<String, CoEditionVO> entry : hazelcastMap) {
            if (entry.getKey().startsWith(prefix) && editionVo.equals(entry.getValue())) {
                keysToRemove.add(entry.getKey());
            }
        }
        keysToRemove.forEach(hazelcastMap::remove);

        return !keysToRemove.isEmpty() ? editionVo : null;
    }

    @Override
    public List<CoEditionVO> getCurrentEditInfo(String docId) {
        return this.getEditInfo(c -> ((String)c.getKey()).startsWith(docId + "_"));
    }

    @Override
    public List<CoEditionVO> getSessionEditInfo(String sessionId) {
        return this.getEditInfo(c -> ((CoEditionVO)c.getValue()).getSessionId() != null && ((CoEditionVO)c.getValue()).getSessionId().equals(sessionId));
    }

    @Override
    public List<CoEditionVO> getAllEditInfo() {
        return this.getEditInfo(c -> true);
    }

    private List<CoEditionVO> getEditInfo(Predicate<Map.Entry<String, CoEditionVO>> filter) {
        IMap<String, CoEditionVO> hazelcastMap = (IMap<String, CoEditionVO>) coEditionCache.getNativeCache();

        return hazelcastMap.entrySet().stream()
                .filter(filter)
                .map(Map.Entry::getValue)
                .toList();
    }

}

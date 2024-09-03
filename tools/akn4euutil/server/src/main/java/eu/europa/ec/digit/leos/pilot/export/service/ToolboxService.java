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
package eu.europa.ec.digit.leos.pilot.export.service;

import eu.europa.ec.digit.leos.pilot.export.exception.ToolboxServiceException;
import eu.europa.ec.digit.leos.pilot.export.model.ImportOptionsFormat;

import java.io.IOException;

public interface ToolboxService {
    /**
     * Send a LEG file to the code converter
     * @param legFile Data of the LEG file zip
     * @param legName Name of the LEG file
     * @param importOptions Content of the context.(xml | json) that is needed from the converter
     * @param importOptionsFormat Format of the import options (XML or JSON)
     * @throws ToolboxServiceException Is thrown if given parameter are wrong or converter send error response
     * @throws IOException Is thrown if an error occurs while processing data
     * */
    byte[] sendLegToConverter(byte[] legFile, String legName, String importOptions, ImportOptionsFormat importOptionsFormat)
        throws ToolboxServiceException, IOException;
}

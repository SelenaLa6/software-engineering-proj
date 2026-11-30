package impdatastore;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

import impserver.FileLocation;
import project.datastore.DataStoreApi;
import project.datastore.LoadDataRequest;
import project.datastore.LoadDataResponse;
import project.datastore.LoadResponseCode;
import project.datastore.StoreDataRequest;
import project.datastore.StoreDataResponse;
import project.datastore.StoreResponseCode;
import project.server.DataLocation;

public class DataStoreImp implements DataStoreApi {
    
    public LoadDataResponse load(LoadDataRequest request) {

        try {

            if (request == null ||
                request.getLoadLocation() == null
            ) {
                return new LoadDataResponseImp(null, LoadResponseCode.MISSING_PARAMETER_OR_INFO);
            }

            if (!request.getLoadLocation().exists()) {
                return new LoadDataResponseImp(null, LoadResponseCode.LOCATION_NOT_FOUND);
            }

            Collection<Integer> loadedData = read(request.getLoadLocation());
            
            if (loadedData != null) {
                return new LoadDataResponseImp(loadedData, LoadResponseCode.SUCCESS);
            } else {
                return new LoadDataResponseImp(null, LoadResponseCode.FAILURE);
            }
            
        } catch (IllegalArgumentException e) {

            return new LoadDataResponseImp(null, LoadResponseCode.INCOMPATIBLE_DATA_LOCATION);

        } catch (Exception e) {

            return new LoadDataResponseImp(null, LoadResponseCode.FAILURE);

        }
        
    }

    public StoreDataResponse store(StoreDataRequest request) {

        try {

            if (request == null ||
                request.getData() == null ||
                request.getStoreLocation() == null
            ) {
                return new StoreDataResponseImp(StoreResponseCode.MISSING_PARAMETER_OR_INFO);
            }

            if (!request.getStoreLocation().exists()) {
                return new StoreDataResponseImp(StoreResponseCode.LOCATION_NOT_FOUND);
            }

            Collection<String> dataToWrite = request.getData();
            Boolean writeSuccessful = write(request.getStoreLocation(), dataToWrite);

            if (writeSuccessful) {
                return new StoreDataResponseImp(StoreResponseCode.SUCCESS);
            } else {
                return new StoreDataResponseImp(StoreResponseCode.FAILURE);
            }

        } catch (IllegalArgumentException e) {

            return new StoreDataResponseImp(StoreResponseCode.INCOMPATIBLE_DATA_LOCATION);

        } catch (Exception e) {

            return new StoreDataResponseImp(StoreResponseCode.FAILURE);

        }
    }

    private Collection<Integer> read(DataLocation dl) throws IOException {
        
        try {

            if (dl instanceof FileLocation) {

                FileReader reader = (FileReader) dl.getReader();
                Collection<Integer> data = new ArrayList<>();
                String token = "";

                while (reader.ready()) {
                    Character c = Character.toChars(reader.read())[0];
                    if (Character.isDigit(c)) {
                        token = token + c;
                    } else if (!token.isEmpty()) {
                        Integer num = Integer.parseInt(token);
                        data.add(num);
                        token = "";
                    }
                }

                if (!token.isEmpty()) {
                    Integer num = Integer.parseInt(token);
                    data.add(num);
                }

                reader.close();
                return data;

            } else {
                throw new IllegalArgumentException("No behavior defined for " + dl.getClass());
            }

        } catch (Exception e) {
            throw e;
        }
    }

    private Boolean write(DataLocation dl, Collection<String> dataToWrite) throws IOException {

        try {

            if (dl instanceof FileLocation) {
                
                FileWriter writer = (FileWriter) dl.getWriter();

                for (String str : dataToWrite) {
                    writer.write(str);
                }

                writer.close();

                return true;

            } else {
                throw new IllegalArgumentException("No behavior defined for " + dl.getClass());
            }

        } catch (Exception e) {
            throw e;
        }
    }

}

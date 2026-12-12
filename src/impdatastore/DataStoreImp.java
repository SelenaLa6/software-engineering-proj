package impdatastore;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;

import impserver.FileLocation;
import impserver.StringList;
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

            if (request == null) {
                return new LoadDataResponseImp(null, LoadResponseCode.MISSING_PARAMETER_OR_INFO, "Missing request");
            }
            if (request.getLoadLocation() == null) {
                return new LoadDataResponseImp(null, LoadResponseCode.MISSING_PARAMETER_OR_INFO, "Missing DataLocation");
            }
            if (!request.getLoadLocation().exists()) {
                return new LoadDataResponseImp(null, LoadResponseCode.LOCATION_NOT_FOUND, "Specified location does not exist");
            }

            Collection<Integer> loadedData = read(request.getLoadLocation());
            
            if (loadedData != null) {
                return new LoadDataResponseImp(loadedData, LoadResponseCode.SUCCESS);
            } else {
                return new LoadDataResponseImp(null, LoadResponseCode.FAILURE);
            }
            
        } catch (IllegalArgumentException e) {

            return new LoadDataResponseImp(null, LoadResponseCode.INCOMPATIBLE_DATA_LOCATION, e.getMessage());

        } catch (Exception e) {

            return new LoadDataResponseImp(null, LoadResponseCode.FAILURE, e.getMessage());

        }
        
    }

    public StoreDataResponse store(StoreDataRequest request) {

        try {

            if (request == null) {
                return new StoreDataResponseImp(StoreResponseCode.MISSING_PARAMETER_OR_INFO, "Missing request");
            }
            if (request.getData() == null) {
                return new StoreDataResponseImp(StoreResponseCode.MISSING_PARAMETER_OR_INFO, "Missing data to store");
            }
            if (request.getStoreLocation() == null) {
                return new StoreDataResponseImp(StoreResponseCode.MISSING_PARAMETER_OR_INFO, "Missing DataLocation");
            }

            Collection<String> dataToWrite = request.getData();
            write(request.getStoreLocation(), dataToWrite);

            return new StoreDataResponseImp(StoreResponseCode.SUCCESS);

        } catch (IllegalArgumentException e) {

            return new StoreDataResponseImp(StoreResponseCode.INCOMPATIBLE_DATA_LOCATION, e.getMessage());

        } catch (Exception e) {

            return new StoreDataResponseImp(StoreResponseCode.FAILURE, e.getMessage());

        }
    }

    private Collection<Integer> read(DataLocation dl) throws IOException {

        try {

            if (dl instanceof FileLocation) {

                FileReader fileReader = (FileReader) dl.getReader();
                Collection<Integer> data = new ArrayList<>();
                String token = "";

                try {
                    while (fileReader.ready()) {
                        Character c = Character.toChars(fileReader.read())[0];
                        if (Character.isDigit(c)) {
                            token = token + c;
                        } else if (!token.isEmpty()) {
                            Integer num = Integer.parseInt(token);
                            data.add(num);
                            token = "";
                        }
                    }
                } finally {
                    fileReader.close();
                }

                if (!token.isEmpty()) {
                    Integer num = Integer.parseInt(token);
                    data.add(num);
                }

                
                return data;

            } else if (dl instanceof StringList) {

                Collection<Integer> data = new ArrayList<>();
                
                for (String item : ((StringList) dl).readValues()) {
                    data.add(Integer.parseInt(item));
                }

                return data;

            } else {
                throw new IllegalArgumentException("No behavior defined for " + dl.getClass());
            }

        } catch (Exception e) {
            throw e;
        }
    }

    private void write(DataLocation dl, Collection<String> dataToWrite) throws IOException {

        try {

            if (dl instanceof FileLocation) {
                
                FileWriter writer = (FileWriter) dl.getWriter();

                for (String str : dataToWrite) {
                    writer.write(str);
                }

                writer.close();

            } else if (dl instanceof StringList) {
            
                ((StringList) dl).writeValues(dataToWrite);

            } else {
                throw new IllegalArgumentException("No behavior defined for " + dl.getClass());
            }

        } catch (Exception e) {
            throw e;
        }
    }

}

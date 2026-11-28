// File: service/ServiceHistoryService.java
package service;

import model.ServiceHistory;
import java.util.List;

public interface ServiceHistoryService {

    List<ServiceHistory> getAllHistory();
}
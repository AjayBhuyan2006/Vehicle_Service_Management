// File: service/impl/ServiceHistoryServiceImpl.java
package service.impl;

import dao.ServiceHistoryDao;
import model.ServiceHistory;
import service.ServiceHistoryService;

import java.util.List;

public class ServiceHistoryServiceImpl implements ServiceHistoryService {

    private final ServiceHistoryDao serviceHistoryDao;

    public ServiceHistoryServiceImpl(ServiceHistoryDao serviceHistoryDao) {
        this.serviceHistoryDao = serviceHistoryDao;
    }

    @Override
    public List<ServiceHistory> getAllHistory() {
        return serviceHistoryDao.findAll();
    }
}
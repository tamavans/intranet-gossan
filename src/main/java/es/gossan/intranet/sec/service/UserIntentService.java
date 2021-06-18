package es.gossan.intranet.sec.service;

public interface UserIntentService {

    int updateIntent(String username);

    int initIntent(long codCliente);
}

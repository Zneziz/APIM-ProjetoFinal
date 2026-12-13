package br.edu.ifsp.lms.execucao.infrastructure.client;

import org.springframework.http.HttpStatusCode;

public class ExecucaoIntegracaoException extends RuntimeException {

    private final HttpStatusCode status;
    private final String codigoErro;

    public ExecucaoIntegracaoException(HttpStatusCode status, String codigoErro, String message) {
        super(message);
        this.status = status;
        this.codigoErro = codigoErro;
    }

    public ExecucaoIntegracaoException(HttpStatusCode status, String codigoErro, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.codigoErro = codigoErro;
    }

    public HttpStatusCode getStatus() {
        return status;
    }

    public String getCodigoErro() {
        return codigoErro;
    }
}

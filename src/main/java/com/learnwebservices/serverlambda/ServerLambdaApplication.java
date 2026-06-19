package com.learnwebservices.serverlambda;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPConstants;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.w3c.dom.Document;

import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;
import java.util.function.UnaryOperator;

@SpringBootApplication
@RegisterReflectionForBinding({HelloRequest.class, HelloResponse.class})
@Slf4j
public class ServerLambdaApplication {

    // JAXBContext is thread safe
    private final JAXBContext jaxbContext;

    public static void main(String[] args) {
        SpringApplication.run(ServerLambdaApplication.class, args);
    }

    @SneakyThrows
    public ServerLambdaApplication() {
        jaxbContext = JAXBContext.newInstance(HelloRequest.class, HelloResponse.class);
    }

    @Bean
    public Function<JsonEnvelope, JsonEnvelope> sayHello() {
        return
                handleError(
                        handleJsonEnvelope(
                                handleSoapEnvelope(
                                        handleSoapBody(
                                                handleHelloRequest()
                                        ))));
    }

    private UnaryOperator<JsonEnvelope> handleJsonEnvelope(UnaryOperator<String> soapHandler) {
        return jsonRequest -> {
            var soapRequest = jsonRequest.getBody();
            var soapResponse = soapHandler.apply(soapRequest);
            return new JsonEnvelope(soapResponse);
        };
    }

    private UnaryOperator<String> handleSoapEnvelope(UnaryOperator<Document> soapBodyHandler) {
        return requestXml ->
                handleSoapEnvelopeInternal(requestXml, soapBodyHandler);
    }

    @SneakyThrows
    private String handleSoapEnvelopeInternal(String requestXml, UnaryOperator<Document> soapBodyHandler) {
        var factory = MessageFactory.newInstance();
        var soapRequestMessage = factory.createMessage(null, new ByteArrayInputStream(requestXml.getBytes(StandardCharsets.UTF_8)));
        var soapRequestBody = soapRequestMessage.getSOAPBody().extractContentAsDocument();

        var soapResponseBody = soapBodyHandler.apply(soapRequestBody);
        var soapResponseMessage = factory.createMessage();
        var body = soapResponseMessage.getSOAPBody();
        body.addDocument(soapResponseBody);
        var out = new ByteArrayOutputStream();
        soapResponseMessage.writeTo(out);
        return out.toString(StandardCharsets.UTF_8);
    }

    private UnaryOperator<Document> handleSoapBody(Function<HelloRequest, HelloResponse> requestHandler) {
        return requestSoapBody ->
            handleSoapBodyInternal(requestSoapBody, requestHandler);

    }

    @SneakyThrows
    private Document handleSoapBodyInternal(Document requestSoapBody, Function<HelloRequest, HelloResponse> requestHandler) {
        var unmarshaller = jaxbContext.createUnmarshaller();
        var helloRequest = unmarshaller.unmarshal(requestSoapBody, HelloRequest.class).getValue();

        var helloResponse = requestHandler.apply(helloRequest);
        var marshaller = jaxbContext.createMarshaller();
        var factory = DocumentBuilderFactory.newInstance();
        var builder = factory.newDocumentBuilder();
        var document = builder.newDocument();
        marshaller.marshal(helloResponse, document);
        return document;
    }

    private Function<HelloRequest, HelloResponse> handleHelloRequest() {
        return helloRequest -> {
            log.debug("Request: {}", helloRequest.getName());
            return new HelloResponse("Hello %s!".formatted(helloRequest.getName()));
        };
    }

    private UnaryOperator<JsonEnvelope> handleError(UnaryOperator<JsonEnvelope> delegate) {
        return jsonRequest -> {
            try {
                return delegate.apply(jsonRequest);
            }
            catch (Exception throwable) {
                // Create SOAP Fault
                return createJsonEnvelope(createSoapFault(throwable.getMessage()));
            }
        };
    }

    @SneakyThrows
    private String createSoapFault(String message) {
        var factory = MessageFactory.newInstance();
        var soapMessage = factory.createMessage();
        var body = soapMessage.getSOAPBody();
        body.addFault(new QName(SOAPConstants.URI_NS_SOAP_ENVELOPE, "Client"), message);
        var out = new ByteArrayOutputStream();
        soapMessage.writeTo(out);
        return out.toString(StandardCharsets.UTF_8);
    }

    private JsonEnvelope createJsonEnvelope(String soapFault) {
        return new JsonEnvelope(soapFault);
    }

}

package com.learnwebservices.serverlambda;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.function.context.FunctionCatalog;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ServerLambdaApplicationIT {

	@Autowired
	FunctionCatalog functionCatalog;

	@Test
	@SuppressWarnings("java:S2699") // Checks only the Spring configuration
	void contextLoads() {
	}

	@Test
	void sayHello() throws Exception {
		// Given
		// IntelliJ IDEA can not handle noinspection and language for same statement // noinspection HttpUrlsUsage
		// language=XML
		var requestXml = """
			<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/">
				<soapenv:Header/>
				<soapenv:Body>
					<HelloRequest xmlns="http://learnwebservices.com/services/hello">
						<Name>John Doe</Name>
					</HelloRequest>
				</soapenv:Body>
			</soapenv:Envelope>""";

		// When
		var response = callWith(requestXml);

		// Then
		var responseXml = response.getBody();
		var soapMessage = parse(responseXml);

		var jaxbContext = JAXBContext.newInstance(HelloRequest.class, HelloResponse.class);
		var unmarshaller = jaxbContext.createUnmarshaller();
		var helloResponse = unmarshaller.unmarshal(soapMessage.getSOAPBody().extractContentAsDocument(), HelloResponse.class).getValue();
		assertEquals("Hello John Doe!", helloResponse.getMessage());
	}

	@Test
	void error() throws Exception {
		// Given
		var requestXml = "abc";

		// When
		var response = callWith(requestXml);

		// Then
		var responseXml = response.getBody();
		var soapMessage = parse(responseXml);

		assertThat(soapMessage.getSOAPBody().getFault().getFaultString())
				.startsWith("Unable to create envelope from given source");
	}

	JsonEnvelope callWith(String requestXml) {
		Function<JsonEnvelope, JsonEnvelope> function = functionCatalog.lookup(Function.class, "sayHello"); // Warning with var
		var request = new JsonEnvelope(requestXml);
		return function.apply(request);
	}

	SOAPMessage parse(String responseXml) throws SOAPException, IOException {
		var factory = MessageFactory.newInstance();
		return factory.createMessage(null, new ByteArrayInputStream(responseXml.getBytes(StandardCharsets.UTF_8)));
	}

}

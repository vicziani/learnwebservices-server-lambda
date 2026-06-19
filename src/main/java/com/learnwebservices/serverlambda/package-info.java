@XmlSchema(namespace = "http://learnwebservices.com/services/hello",
        elementFormDefault = XmlNsForm.QUALIFIED, xmlns = @XmlNs(prefix = "lws", namespaceURI = "http://learnwebservices.com/services/hello"))
package com.learnwebservices.serverlambda;

import jakarta.xml.bind.annotation.XmlNs;
import jakarta.xml.bind.annotation.XmlNsForm;
import jakarta.xml.bind.annotation.XmlSchema;
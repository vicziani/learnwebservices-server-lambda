package com.learnwebservices.serverlambda;

import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "HelloResponse")
public class HelloResponse {

    @XmlElement(name = "Message", required = true)
    private String message;

}

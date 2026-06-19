#  Learn web services Hello service Lambda function

This repository contains the source of the AWS Lambda function implemented as
Spring Boot application that 
serves the Hello web service on https://learnwebservices.com site.

The main purpose of the site is to provide a free, public, sample SOAP webservices for everyone. 
These webservices are designed to long live, so they can be used in tutorials, videos, blog posts, Stack Overflow, etc.

If you want to run the web service locally, see the https://github.com/vicziani/learnwebservices-server repository!

## Deploy to AWS Lambda

1. step

```shell
mvnw -Pnative spring-boot:build-image
```

2. step

Upload to Elastic Container Registry

3. step

Create a Lambda function:

* _Entrypoint_: `/cnb/process/web`
* _CMD override_: `sayHello`

For debug log use:

* _CMD override_: `sayHello,-Dlogging.level.com.learnwebservices=debug`
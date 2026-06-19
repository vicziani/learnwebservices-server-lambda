FROM public.ecr.aws/amazonlinux/amazonlinux:2 AS builder

RUN yum -y update \
    && yum install -y unzip tar gzip bzip2-devel ed gcc gcc-c++ gcc-gfortran \
    less libcurl-devel openssl openssl-devel readline-devel xz-devel \
    zlib-devel glibc-static libcxx libcxx-devel llvm-toolset-7 zlib-static \
    && rm -rf /var/cache/yum

ENV GRAAL_FOLDERNAME /graalvm
RUN curl -4 -L https://github.com/graalvm/graalvm-ce-builds/releases/download/jdk-17.0.8/graalvm-community-jdk-17.0.8_linux-x64_bin.tar.gz | tar -xvz
RUN mv graalvm-community-openjdk-17.0.8+7.1 /usr/lib/graalvm
ENV PATH=$PATH:/usr/lib/gradle/bin
ENV JAVA_HOME /usr/lib/graalvm

WORKDIR /app
COPY . .
RUN  ./mvnw native:compile -Pnative

FROM public.ecr.aws/amazonlinux/amazonlinux:2

COPY --from=builder /app/target/learnwebservices-server-lambda .
ENTRYPOINT ["/learnwebservices-server-lambda"]

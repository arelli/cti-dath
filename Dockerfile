FROM ubuntu:22.04

RUN  apt-get update \
  && apt install -y default-jdk && apt install -y maven

COPY ./src /src

RUN cd src && maven package



CMD ["/bin/bash"]

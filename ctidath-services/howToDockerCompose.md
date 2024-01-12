#  CTI-DATH docker compose
This is the docker-compose for the services that CTI-DATH needs to run. It contains an instance of Elasticsearch (for data storage),
an instange of OpenTAXII to publish and share STIX2.1 data, and an instance of ACHE Crawler from the  Visualization, Imaging, and Data Analysis lab of NYU.
It can be running in any server that has access to the instance of CTI-DATH.
## Start OpenTAXII,OpenCTI,Elasticsearch,Kibana and ACHE.
- To run Elasticsearch in production environments, you should at first run:
```bash
sudo sysctl -w vm.max_map_count=262144
```
- Set the Environment Variables for OpenCTI(if docker-compose doesn't do it automatically:
```bash
export $(cat .env | grep -v "#" | xargs)
```
- Start all the servers as containers: 
``` bash
$ docker compose up -d
```
> **Note**: the above .env file contains HARDCODED credentials and UUIDs. Must be replaced in production environments.


Now all the services should be running in parallel:
- **ACHE Crawler**, accessible from a web browser at http://localhost:8081/
- **OpenCTI**, accessible from a web browser at http://localhost:8080/
- **Kibana**, accessible from a web browser at http://localhost:5601/
- **OpenTAXII**, accessible from HTTP with REST requests at http://localhost:9001/(not 9000 as the standard, because the Minio worker for OpenCTI uses it)
- **TORProxy**, accessible from the ACHE crawler with the corresponding configuration, at ports 8118 and 9051.
- **Elasticsearch**, accessible from HTTP with REST requests at http://localhost:9200/

### Configure running services
1. Initialize the API-root and a collection at the **OpenTAXII** server:
   
    ```bash
    docker exec -it [container-ID] bash
    ```
    Ffrom the internal shell we can add an API-root:
    ```bash
    opentaxii-add-api-root -t "a_title" -d "a-description" --default --public
    ```
    Get the API-root-key with curl:
    ```bash
    curl http://localhost:9000/taxii2/
    ```
   > **Note**: The same can be done by executing `opentaxii-add-collection -h`.

    And then create a collection of data:
    ```bash
    opentaxii-add-collection --rootid [api-root-key] -t "title" -d "description" -a "aliases" --public --public-write
    ```
   Now you have a TAXII2.1 server running according to [TAXII2.1 Specification](https://docs.oasis-open.org/cti/taxii/v2.1/csprd02/taxii-v2.1-csprd02.html#_Toc16526025).
2. Add the TAXII stream you've created above, as an input to the OpenCTI:
    - Login to the OpenCTI console (with the credentials found in the .env file)
    - Go to "Data" on the bottom left
    - Go to "Ingestion" on the top middle
    - Go to "TAXII Feeds" on the middle right
    - Go to "+" button on the bottom left.
    - Add a name, description and an authentication type.
    - Add the TAXII server URL(which is in the format `http://[opentaxii-server]:9000/taxii2/[api-root-key(UUIDv4)]` for OpenTAXII servers)
    - Add the TAXII collection ID (a UUIDv4, can be found by querying `http://[opentaxii-server]:9000/taxii2/[api-root-key]/collections` for OpenTAXII servers.)
    - Enable the TAXII connector.
3. TODO


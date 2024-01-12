# Installation of Eclectiq/OpenTAXII Server for STIX/TAXII2.1
OpenTAXII is an open-source TAXII server written in Python. It can be used to disseminate the STIX bundles produced by the CTI-DATH Project. When it runs as a server, it can accept requests in the form of simple HTTP POST or GET to either update the STIX contents of a collection, or query them(e.g. from an OpenCTI instance). *it doesn't support STIX Bundles to be uploaded**(for some reason), and sometimes throws internal server errors(e.g. when a STIX Bundle has been POSTed or at some specific objects), so it is deemed good enough **ONLY for testing** and not for production. There is a docker image of this at [`rellinit/simple_opentaxii2_server`](https://hub.docker.com/repository/docker/rellinit/simple_opentaxii2_server/general), that runs out of the box with minimal need for configuration(initialize an API-root and a collection, see Docker sections below).
## Local Installation commands:
If you are working in your own environment, run it in a venv:
```bash
python3 -m venv .venv
source .venv/bin/activate
```
And then install it, by merging the (**currently** not merged) pull request #267 from *aams-eam*, which implements core version 2.1 functionality:
```bash
git clone https://github.com/eclecticiq/OpenTAXII.git
cd OpenTAXII
git fetch origin pull/267/head:aamseam-taxii2-fix
git switch aamseam-taxii2-fix
python3 setup.py install
opentaxii-run-dev
```
If you prefer to run the server as a docker container, and you are not covererd by the image at [`rellinit/simple_opentaxii2_server`](https://hub.docker.com/repository/docker/rellinit/simple_opentaxii2_server/general), you can build your own below.
## Creating custom Docker image with default Dockerfile
**Once we git fetch the *aams-eam* and git switch to the merged branch**(to include the TAXII2.1 functionality), we can ubild the image locally **with the provided** dockerfile, but first, we must set the maximum payload size for STIX POST requests:
> Sometimes when posting a STIX Object, we may get an HTTP Error 413 (Request Entity Too Large): it means that the current API root is configured to a `max_content_length` smaller than the length of the TAXII2.1 envelope we posted. This can be changed by changing the configuration of the taxii2 server. Go to `OpenTAXII/opentaxii/defaults.yml` and change it to a desired length(must be a positive integer!).


We can then build the custom docker image
```bash
cd OpenTAXII
docker build -t opentaxii_2_custom .
docker run -d -p 9000:9000 opentaxii_2_custom
docker ps
```
> It seems like docker build cannot be run on all machines. On my Windows 11 and on my wsl2 Ubuntu 22.04, it builds and then says `exec entrypoint.sh not found`. On the Debian test server, it runs normally. I've also found that going to OpenTAXII/opentaxii/defaults.yml and setting `return_server_error_details: yes`, prevents an Internal Server Error when POSTing data bigger than 2048 characters.


Now the container should be running, but without a default root-api-key or a collection. To create some, we need to docker exec into the running container:
```bash
docker exec -it [container-ID] bash
```
And from the internal shell we can then add an API-root:
```bash
opentaxii-add-api-root -t "a_title" -d "a-description" --default --public
```
Get the API-root-key with curl:
```bash
curl http://localhost:9000/taxii2/
```
And then create a collection of data:
```bash
opentaxii-add-collection --rootid [api-root-key] -t "title" -d "description" -a "aliases" --public --public-write
```
Now you can POST and query data according to the TAXII2.1 documentation!(but sometimes get internal server errors, and, god forbid, do NOT post STTIX bundles. Dont know why, or if it is per specification, but it does nooooot accept them, throws internal server error.)
> The image can be **uploaded to dockerhub**(after creating one at https://hub.docker.com/repositories/[username]>"Create Repository") like this:
> `docker login -u [DOCKER_USERNAME] -p [PASWORD]`              to login to the DockerHub  
> `docker images`                                               to show the image ID  
> `docker tag [IMAGE_ID] [DOCKER_USERNAME]/[DOCKER_REPO_NAME]`  to correctly tag the image  
> `docker push [DOCKER_USERNAME]/[DOCKER_REPO_NAME]:[TAG]`      to finally push the image to the DockerHub registry.  

## Dockerizing the server - DIY (networking doesn't work)
There is an existing pipeline to create a docker image from source, but we've changed that source. So I created a Dockerfile that works(as of Feb 2024):
```dockerfile
FROM ubuntu:22.04 

RUN  apt-get update \
  && apt install -y python3 git python3.10-venv python3-setuptools curl pip

COPY ./OpenTAXII /OpenTAXII

RUN /bin/bash -c "cd OpenTAXII && python3 -m venv .venv && source .venv/bin/activate && python setup.py install"

COPY ./entrypoint.sh ./entrypoint.sh
CMD ["/bin/bash","entrypoint.sh"]
EXPOSE 9000
```
> Note that the above must be run from the same folder that contains the OopenTAXII directory, *with the merged pull request** as we discussed above.


An `entrypoint.sh` file must be added to the same directory, with the contents:
```bash
#!/bin/bash
cd OpenTAXII
source .venv/bin/activate
opentaxii-run-dev
```
And the image can be finally built with:
```bash
docker build -t my_opentaxii_2 .
```
Now you can run it:
```bash
docker run -i -p 9000:9000 -t my_opentaxii_2
```
**If you want to make changes to the taxii server**, you can now exec into the container:
```bash
docker exec -it <mycontainer> bash
```
And go to the OpenTAXII directory, where you can activate its virtual environment:
```bash
. .venv/bin/activate
```
And finally, you can add an API Root and a collection:
```bash
opentaxii-add-api-root -t mySecondRoot
opentaxii-add-collection --rootid [API-ROOT-KEY] -t "title"  --public --public-write
```
> Also, these commands are available in the virtual enviromnent(not all are documented:)
```
Activate.ps1                      feed_information_client_10.py  opentaxii-create-account  poll_client_10
activate                          flask                          opentaxii-delete-blocks   poll_client_10.py
activate.csh                      fulfillment_client             opentaxii-job-cleanup     pygrun
activate.fish                     fulfillment_client.py          opentaxii-run-dev         python
collection_information_client     inbox_client                   opentaxii-sync-data       python3
collection_information_client.py  inbox_client.py                opentaxii-update-account  python3.10
discovery_client                  inbox_client_10                pip                       query_client
discovery_client.py               inbox_client_10.py             pip3                      query_client.py
discovery_client_10               normalizer                     pip3.10                   validate-patterns
discovery_client_10.py            opentaxii-add-api-root         poll_client
feed_information_client_10        opentaxii-add-collection       poll_client.py
```
> **Note**: For some reason, this way only works from within the container... I cant access the :9000 port from the outside, and it may have to do with the OpenTAXII configuration itself. Tried many things, defaulted back to the original dockerfile(see above section).


# TAXII API-Root and Collection Setup
> This readme is based on this excellent [post](https://aamseam.com/posts/deploy-configure-use-taxii2/#creating-and-accessing-api-roots-and-collections) from [*aams-eam*](https://github.com/aams-eam).

To add a new api-root(a group of collections, with each collection holding STIX objects), run this (inside the same virtual environment, if you use one):
```bash
opentaxii-add-api-root -t "cti-dath-api-root" -d "The CTI-DATH basic api root" --default --public
```
> **Note**: This is not a remote command or request. It is a call directly to the `opentaxii` server that is running in the *same machine*.

Then, you can use `curl` to see your [API-ROOT-KEY], which is a UUID representation of the api root you just created:
```bash
curl http://localhost:9000/taxii2/
```
The response will look like this, and the [API-ROOT-KEY] is `42e280a1-a1f3-4831-ae5a-0612e8ea0fe2` in our case :
```json
{
    "title": "Taxii2 Service",
    "description": "TAXII2 Server",
    "default": "/taxii2/42e280a1-a1f3-4831-ae5a-0612e8ea0fe2/",
    "api_roots": [
        "/taxii2/42e280a1-a1f3-4831-ae5a-0612e8ea0fe2/"
    ]
}
```
And finally, you can create a collection to store/accept your STIX2.1 data:
```bash
opentaxii-add-collection --rootid [API-ROOT-KEY] -t "CTI_DATH_Collection" -d "The CTI-DATH output objects collection" -a "MyCollectionAlias" --public --public-write
```
You can verify the collection is there(and also get its [COLLECTION-KEY]) by running:
```bash
curl http://localhost:9000/taxii2/[API-ROOT-KEY]/collections/
```
The response body will look like this:
```json
{
    "collections": [
        {
            "id": "4f23b52d-9244-463d-aec8-5a1672392595",
            "title": "MyCollection",
            "can_read": true,
            "can_write": true,
            "media_types": [
                "application/stix+json;version=2.1"
            ],
            "description": "This is a collection",
            "alias": "MyCollectionAlias"
        }
    ]
}
```
And the [COLLECTION-KEY] in our case is `4f23b52d-9244-463d-aec8-5a1672392595`.
> Other commands you can run:
```bash
opentaxii-add-api-root -t <some title> # Create an API root
opentaxii-add-collection -h # should return available api roots
opentaxii-add-collection  -r <api root> -t <some title>
opentaxii-create-account -u <username> -p <password>
```
## Posting and Requesting STIX Objects
Now that you have a working API-ROOT and a Collection, you can post and request STIX2.1 data in JSON format. More info can be found at the relevant chapter of the official [TAXII2.1 Specification](https://docs.oasis-open.org/cti/taxii/v2.1/csprd02/taxii-v2.1-csprd02.html#_Toc16526025).
### Example STIX2.1 data POST 
We can post STIX objects with simple HTTP post requests, like the following:
```bash
curl --location 'http://localhost:9000/taxii2/[API-ROOT-KEY]/collections/[COLLECTION-KEY]/objects/' \
--header 'Content-Type: application/taxii+json;version=2.1' \
--header 'Accept: application/taxii+json;version=2.1' \
--data '{
  "more": true,
  "next": "123456789",
  "objects": [
    {
            "type": "malware",
            "spec_version": "2.1",
            "id": "malware--fdd60b30-b67c-41e3-b0b9-f01faf20d111",
            "created": "2014-02-20T09:16:08.989Z",
            "modified": "2014-02-20T09:16:08.989Z",
            "name": "Poison Ivy",
            "malware_types": [
                "remote-access-trojan"
            ],
            "is_family": false
        },
        {STIX_object_2},
        .....
        {STIX_object_n}
  ]
}'
```
The headers are required by TAXII2.1 standards, and the --data contains a TAXII [envelope](https://docs.oasis-open.org/cti/taxii/v2.1/os/taxii-v2.1-os.html#_2njtsnfo6dhz). Inside the envelope, in the objects field, we can add a list of our STIX objects.  
To ensure the POST worked, we can expect a similar server response, with HTTP code 202(ACCEPTED):
```json
{
    "id": "8cc92a2c-55ca-4ad6-9e08-0ea22737bcc4",
    "status": "complete",
    "request_timestamp": "2024-02-07T09:27:20.917848Z",
    "total_count": 1,
    "success_count": 1,
    "failure_count": 0,
    "pending_count": 0,
    "successes": [
        {
            "id": "malware--fdd60b30-b67c-41e3-b0b9-f01faf20d111",
            "version": "2014-02-20T09:16:08.989000Z"
        }
    ]
}
```

### Example STIX2.1 data GET
To get all the STIX data from a collection, we can run a simple GET request:
```bash
curl --location 'http://localhost:9000/taxii2/[API-ROOT-KEY]/collections/[COLLECTION-KEY]/objects/'
```
The contents of the collection will be returned in the form of a json string, with HTTP code 200(OK):
```json
{
    "more": false,
    "objects": [
        {
            "id": "identity--733c5838-34d9-4fbf-949c-62aba761184c",
            "type": "identity",
            "spec_version": "identity",
            "created": "2016-08-23T18:05:49.307Z",
            "modified": "2016-08-23T18:05:49.307Z",
            "name": "Disco Team",
            "description": "Disco Team is the name of an organized threat actor crime-syndicate.",
            "identity_class": "organization",
            "contact_information": "disco-team@stealthemail.com"
        },
        {
            "id": "malware--fdd60b30-b67c-41e3-b0b9-f01faf20d111",
            "type": "malware",
            "spec_version": "malware",
            "created": "2014-02-20T09:16:08.989Z",
            "modified": "2014-02-20T09:16:08.989Z",
            "name": "Poison Ivy",
            "malware_types": [
                "remote-access-trojan"
            ],
            "is_family": false
        },
        ...
    ]
}
```


## Integration with OpenCTI
//TODO  
On the OpenCTI interface, go to Data(low left corner)>Integrations(center up)>"TAXII Feeds"(middle right)>"+"(low right).


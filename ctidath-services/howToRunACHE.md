## Running a clearnet crawl with Ache Crawler as a Docker Container
<a href="https://github.com/VIDA-NYU/ache/">Ache Crawler</a> is an open source focused crawler, and it will be the first thing to set up for the whole CTI-DATT project. This is because it constitutes the main data source for the sole project. My aim for this PoC is to make it work reliably in a containerized form for some basic inputs, that can be enhanced in the future after the PoC demonstration. Also, for some reason the Ache Hyper-V VM I tried in the beginning as a sandbox can’t cooperate with the dockerized standard kafka distribution, and it is a mess to maintain. This is why I am trying to run kafka, elasticsearch AND ache in <a href=docker.com>docker</a> containers(that can be spun up inside a Hyper-V vm if needed)!  
Of course, *docker* needs to be installed locally, but this is outside the scope of this work.
### Building an Ache Image for Docker
Ache can be either containerized from source with the official given Dockerfile, or fetched from the official *vidanyu/ache* docker registry. I chose to create the container from source, to have more control over the process in the future.  
To begin with, I created the image on my windows (host) machine using *Powershell*(also WSL2 can be used interchangeably):
```bash
git clone https://github.com/ViDA-NYU/ache.git
cd ache && docker build -t ache .  
```
The build process takes about 10 minutes average and this is normal. The Dockerfile contains two layers(the first of which does the project building using Gradle). ALso, due to huge filenames in files of the repo, downloading with git was problematic, so I resorted to manual downlading and unpackaging of the repo from their github page.


### Running an Ache clearnet crawl in a Container
We first create a directory to act as a working environment(using WSL2 now).
```
mkdir ache_environment
cd ache_environment
```
We create a configuration file for the crawler: this file will be passed into the container by a shared volume(`-v` in docker). We can find the complete "default" configuration file in *ache_main\config\sample_config\ache.yml*, and copy only what we need (it is neatly commented).
```bash
nano ache.yml
```
It is suggested to change the following, for easy testing:
```
target_storage.data_format.type: FILESYSTEM_HTML
target_storage.visited_page_limit: 1000
```

We next need ot create a URL seed file: this will be the list of links that our crawler will begin its crawl off of. The entries must be new-line delimited.

```
nano seeds.txt
echo "https://unit42.paloaltonetworks.com/" > seeds.txt
```
To finally run the container (in PowerShell):
```Powershell
$ docker run -v ${PWD}:/config -v ${PWD}/data:/data -p 8080:8080 ache startCrawl -c /config/ -s /config/seeds.txt -o /data/
```
... or in WSL2 Ubuntu 22.04:
```bash
$ docker run -v $PWD:/config -v $PWD/data:/data -p 8080:8080 ache startCrawl -c /config/ -s /config/seeds.txt -o /data/
```
The `-v` option sets up two shared volumes to share files from the local (host) filesystem, with the container: for example, `$PWD`(the current working directory in the terimal) will be mounted inside the container as [`WORKDIR``]/config, where `WORKDIR` is defined in *ache_main/Dockerfile*.  
Ache crawler will now run in the existing terminal. It can be monitored from the CLI output or from its web interface at *localhost:8080*.  
To stop the crawler, the container must be stopped (a mere SIGINT doesnt work for some reason, probably due to the hundreds of java processes that fork off the crawler). To do this, run:
```Powershell
docker ps
docker stop [CONTAINER_ID_or_NAME]
```
Now, all the scraped data will be in a subfolder named *data/default/data_pages* inside our current working directory. Because we specified `FILESYSTEM_HTML` in the configuration file, the results of the crawl will be stored in html format, and because we specified the `hash_file_name: true`, the names of the files will be a non-human-readable hash, and not the actual title of the website. Also, all the files are saved without a file extension, so to view them in our browser, we must change their file type from simple "File" to `.html`.


## Running a **Dark Web** crawl using Ache, elasticsearch and torproxy as Containers
We can run a Dark Web crawl using *Ache* as a crawler, and the pre-configured <a href=https://hub.docker.com/r/dperson/torproxy/>*torproxy*</a> as our endpoint to the TOR network. As this serves the future integration of the project, an <a href=https://github.com/elastic/elasticsearch>*elasticsearch*</a> component will be integrated to this part of the project, also in a container form. This can be all done using `docker-compose` and a simple *docker-compose.yml* file and an *ache.yml* file, provided by the developers of *ache*.


### Some `docker-compose` magic
First, we need to `cd` into the directory that contains the pre-configured files.
``` bash
cd \ache_main\config\config_docker_tor
```
Verify that we wave `docker-compose` installed:
```bash
docker-compose -v
```
Spin the containers up (in the background, with -d), all in one with:
```bash
docker-compose up -d
```
(<mark>note</mark> that docker engine must be running! if not, manually execute docker.)  
Now, the three containers should be running. No results will be visible for the first miniute or so, because *torproxy* takes a while to establish a connection. We can monitor the output of each container with:
```bash
docker-compose logs -f
```
Also, **we can monitor the crawl through a browser, on *localhost:8080***, if we use the provided *ache.yml* file.

An example configuration is presented below. The output of the crawl will be html files, located in `/data-ache/default/data_pages`(there is no elasticsearch).
```conf
target_storage.data_format.type: FILESYSTEM_HTML
target_storage.visited_page_limit: 100000

link_storage.link_strategy.use_scope: true
link_storage.link_strategy.outlinks: true
link_storage.scheduler.host_min_access_interval: 1000

crawler_manager.downloader.torproxy: http://torproxy:8118
crawler_manager.downloader.torproxy.max_retry_count: 3
crawler_manager.downloader.torproxy.socket_timeout: 300000
crawler_manager.downloader.torproxy.connection_timeout: 300000
crawler_manager.downloader.torproxy.connection_request_timeout: 300000
```

**Important: if the 'docker-compose up -d' returns some error like "...the docker daemon is not running...", you must enable Docker at startup.**


Note: A good starting point with seeds is:
```
http://zqktlwiuavvvqqt4ybvgvi7tyo4hjl5xgfuvpdf6otjiycgwqbym2qad.onion
http://jgwe5cjqdbyvudjqskaajbfibfewew4pndx52dye7ug3mt3jimmktkid.onion/
http://2jwcnprqbugvyi6ok2h2h7u26qc6j5wxm7feh3znlh2qu3h6hjld4kyd.onion/
http://6nhmgdpnyoljh5uzr5kwlatx2u3diou4ldeommfxjz3wkhalzgjqxzqd.onion/
http://s4k4ceiapwwgcm3mkb6e4diqecpo7kvdnfr5gg7sph7jjppqkvwwqtyd.onion/
http://breachedu76kdyavc6szj6ppbplfqoz3pgrk3zw57my4vybgblpfeayd.onion/
https://exploitivzcm5dawzhe6c32bbylyggbjvh5dyvsvb5lkuz5ptmunkmqd.onion/
http://rutordeepkpafpudl22pbbhzm4llbgncunvgcc66kax55sc4mp4kxcid.onion/
http://verified3vr2kdbnza6c3e5ak4z5xmtti4hx36dfg3kbi6pwekztvsqd.onion/
http://cryptbbtg65gibadeeo2awe3j7s6evg7eklserehqr4w4e2bis5tebid.onion/
http://cnw4acab23przeum6ios6pw63ivxxbrvpclz5yssflkos6ano6oq4fqd.onion/
http://rampjcdlqvgkoz5oywutpo6ggl7g6tvddysustfl6qzhr5osr24xxqqd.onion/
https://bidenjxwb7khlh3djrmi6zkkmggiuoh6cnxll7my7uk25ohe27pcfryd.onion/
https://cvvamoggrcopaeehscyic6xu3q5lbameo3kv3q3ptpfa5bsq2vrbjsad.onion/
```
...(which branches out to at least thousands of other websites!). All the above sites were active on December 2023. Many of them need a login and/or some kind of captcha!

Finally, we can add the .html extension all the scraped websites, to access them on a safe sandbox browser for testing, manually. We can use this command on WSL:
```bash
for f in *.onion*; do mv -- "$f" "${f%.txt}.html"; done
```

Also, it is worth noting that the crawl usually fails after a few hundred crawled pages, probably due to the websites blocking crawler's access from the specific IP our requests are coming from. We can possibly mitigate that by changing the TOR exit node every 5-10 mins. It is a process that requires nearly a miniute, and will significantly slow down the proccess of crawling even more than the painfully slow 0.35 websites/second.

### Safety Notice
It is important to note, that **docker IS NOT a secure sandbox environment!**. The above are meant to be executed INSIDE a
Hyper-V VM(type 1 supervisor)! The process is the same as in the windows, test machine(...docker!).

FROM docker.elastic.co/elasticsearch/elasticsearch:8.12.2

# Install IK Analysis plugin for Chinese text segmentation
RUN elasticsearch-plugin install --batch https://release.infinilabs.com/analysis-ik/stable/elasticsearch-analysis-ik-8.12.2.zip

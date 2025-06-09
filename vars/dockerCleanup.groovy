def call(CONTAINER_NAME, DOCKER_REGISTRY, DOCKER_IMAGE, FULL_IMAGE_NAME) {
    // Stop and remove container if running
    sh """
    if docker ps -a --format '{{.Names}}' | grep -w ${CONTAINER_NAME}; then
        echo "Stopping and removing container ${CONTAINER_NAME}..."
        docker stop ${CONTAINER_NAME} || true
        docker rm ${CONTAINER_NAME} || true
    else
        echo "No existing container named ${CONTAINER_NAME} found."
    fi
    """
    
    // Add sleep to ensure that the container is properly removed before moving on to the next step
    sh 'sleep 2'

    // Remove image by FULL_IMAGE_NAME
    sh """
    if docker images --format '{{.Repository}}:{{.Tag}}' | grep -w ${FULL_IMAGE_NAME}; then
        echo "Removing image ${FULL_IMAGE_NAME}..."
        docker rmi ${FULL_IMAGE_NAME} || true
    else
        echo "Image ${FULL_IMAGE_NAME} not found, skipping."
    fi
    """
    
    // Add sleep to ensure image removal completes
    sh 'sleep 2'

    // Optional: remove latest matching image by tag (if needed)
    sh """
    LAST_TAG=\$(docker images --filter=reference="${DOCKER_REGISTRY}/${DOCKER_IMAGE}:*" --format '{{.Tag}}' | sort -r | head -n 1)
    if [ -n "\$LAST_TAG" ]; then
        echo "Checking additional cleanup for tag: \$LAST_TAG"
        docker rmi ${DOCKER_REGISTRY}/${DOCKER_IMAGE}:\$LAST_TAG || true
    fi
    """
    
    // Add sleep after cleaning the tag
    sh 'sleep 2'

    // Clean up dangling images
    sh "docker image prune -f || true"
}

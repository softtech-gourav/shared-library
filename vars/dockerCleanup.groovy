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
    sh 'sleep 2'

    // Remove exact full image
    sh """
    if docker images --format '{{.Repository}}:{{.Tag}}' | grep -F '${FULL_IMAGE_NAME}'; then
        echo "Removing image ${FULL_IMAGE_NAME}..."
        docker rmi -f ${FULL_IMAGE_NAME} || true
    else
        echo "Image ${FULL_IMAGE_NAME} not found, skipping."
    fi
    """
    sh 'sleep 2'

    // Optional: remove other images with same tag (only if tag is not a build-id)
    def tag = FULL_IMAGE_NAME.tokenize(':')[-1]
    if (!tag.startsWith('build-')) {
        sh """
        MATCHED_IMAGES=\$(docker images --format '{{.Repository}}:{{.Tag}}' | grep -F ':${tag}' || true)
        if [ -n "\$MATCHED_IMAGES" ]; then
            echo "Removing all images with tag: ${tag}"
            for img in \$MATCHED_IMAGES; do
                docker rmi -f \$img || true
            done
        else
            echo "No images found with tag ${tag}"
        fi
        """
        sh 'sleep 2'
    }

    // Clean dangling images
    sh "docker image prune -f || true"
}

// vars/gitCloneProject.groovy
def call(String projectName, String branch = 'main') {
    def gitUtils = new org.groovenexus.GitUtils(steps)
    gitUtils.cloneFromGit(projectName, branch)

    // 🔄 Ensure correct remote URL is set (especially useful after repo transfer)
    def repoUrl = "https://bitbucket.org/tinggitai/${projectName}.git"
    steps.sh "git remote set-url origin ${repoUrl}"
}

# 贡献指南

感谢您考虑为 LapinekoDrive 项目做出贡献！以下是帮助您参与项目的指南。

## 多语言支持

本项目的文档支持中文、英语和法语。欢迎帮助我们改进或补充任何语言的文档。

## 贡献流程

1. Fork 此仓库
2. 创建您的功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交您的更改 (`git commit -m '添加一些功能'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 创建一个 Pull Request

## 开发环境设置

1. 确保您已安装 JDK 8 或更高版本
2. 配置 Hadoop 环境（单节点或集群）
3. 安装 MySQL 并使用 `sql/init.sql` 创建数据库架构
4. 在 `config/database.properties` 中更新数据库连接信息
5. 在 `src/main/java/com/clouddrive/util/HDFSUtil.java` 中更新 HDFS URL

## 代码规范

- 请遵循项目现有的代码风格和命名约定
- 为新类和方法添加适当的 Javadoc 注释
- 编写清晰的提交消息，解释您所做的更改

## 拉取请求指南

1. 更新 README.md 以反映您所做的更改（如适用）
2. 如果添加新功能，请更新相关文档
3. 确保您的代码通过所有测试
4. 确保您的代码遵循项目的代码风格

## 功能建议

如果您有新功能建议，请创建一个 Issue 并标记为 "enhancement"，说明该功能的用途和您认为应该如何实现。

## 报告问题

使用 Issue 跟踪器报告问题：

1. 检查问题是否已经存在
2. 创建一个新 Issue
3. 清楚地描述问题
4. 包括重现问题的步骤
5. 描述预期行为和实际行为
6. 如可能，添加屏幕截图
7. 指定您的操作系统、Java 版本和 Hadoop 版本

## 联系我们

如有任何问题，请通过 Issues 联系项目维护者。

---

# Contribution Guidelines

Thank you for considering contributing to the LapinekoDrive project! Here are guidelines to help you get involved.

## Multilingual Support

This project's documentation supports Chinese, English, and French. We welcome help improving or supplementing documentation in any language.

## Contribution Process

1. Fork this repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Create a Pull Request

## Development Environment Setup

1. Ensure you have JDK 8 or higher installed
2. Configure Hadoop environment (single-node or cluster)
3. Install MySQL and create the database schema using `sql/init.sql`
4. Update database connection information in `config/database.properties`
5. Update HDFS URL in `src/main/java/com/clouddrive/util/HDFSUtil.java`

## Coding Standards

- Please follow the existing code style and naming conventions in the project
- Add appropriate Javadoc comments for new classes and methods
- Write clear commit messages explaining your changes

## Pull Request Guidelines

1. Update README.md with details of changes (if applicable)
2. Update documentation if you add new functionality
3. Make sure your code passes all tests
4. Ensure your code follows the project's code style

## Feature Suggestions

If you have a feature suggestion, create an Issue marked as "enhancement" explaining what the feature would do and how you think it should be implemented.

## Reporting Issues

Use the Issue tracker to report issues:

1. Check if the issue already exists
2. Create a new Issue
3. Clearly describe the issue
4. Include steps to reproduce the issue
5. Describe expected behavior and actual behavior
6. Add screenshots if possible
7. Specify your OS, Java version, and Hadoop version

## Contact Us

If you have any questions, contact the project maintainers via Issues.

---

# Directives de Contribution

Merci d'envisager de contribuer au projet LapinekoDrive ! Voici les directives pour vous aider à participer.

## Support Multilingue

La documentation de ce projet est disponible en chinois, anglais et français. Nous accueillons favorablement toute aide pour améliorer ou compléter la documentation dans n'importe quelle langue.

## Processus de Contribution

1. Faites un fork de ce dépôt
2. Créez votre branche de fonctionnalité (`git checkout -b feature/amazing-feature`)
3. Validez vos modifications (`git commit -m 'Ajouter une fonctionnalité'`)
4. Poussez vers la branche (`git push origin feature/amazing-feature`)
5. Créez une Pull Request

## Configuration de l'Environnement de Développement

1. Assurez-vous d'avoir installé JDK 8 ou supérieur
2. Configurez l'environnement Hadoop (nœud unique ou cluster)
3. Installez MySQL et créez le schéma de base de données en utilisant `sql/init.sql`
4. Mettez à jour les informations de connexion à la base de données dans `config/database.properties`
5. Mettez à jour l'URL HDFS dans `src/main/java/com/clouddrive/util/HDFSUtil.java`

## Normes de Codage

- Veuillez suivre le style de code et les conventions de nommage existants dans le projet
- Ajoutez des commentaires Javadoc appropriés pour les nouvelles classes et méthodes
- Rédigez des messages de commit clairs expliquant vos modifications

## Directives pour les Pull Requests

1. Mettez à jour README.md avec les détails des modifications (si applicable)
2. Mettez à jour la documentation si vous ajoutez de nouvelles fonctionnalités
3. Assurez-vous que votre code passe tous les tests
4. Assurez-vous que votre code suit le style de code du projet

## Suggestions de Fonctionnalités

Si vous avez une suggestion de fonctionnalité, créez un Issue marqué comme "enhancement" expliquant ce que ferait la fonctionnalité et comment vous pensez qu'elle devrait être implémentée.

## Signalement de Problèmes

Utilisez le système de suivi des Issues pour signaler les problèmes :

1. Vérifiez si le problème existe déjà
2. Créez un nouvel Issue
3. Décrivez clairement le problème
4. Incluez les étapes pour reproduire le problème
5. Décrivez le comportement attendu et le comportement réel
6. Ajoutez des captures d'écran si possible
7. Spécifiez votre OS, version Java et version Hadoop

## Contactez-nous

Si vous avez des questions, contactez les mainteneurs du projet via Issues. 
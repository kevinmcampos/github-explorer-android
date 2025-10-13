package dev.kevincampos.githubexplorer.domain.model

data class FeedKey(val sortOption: SortOption) {
    override fun toString(): String = "sort=${sortOption.name}"
}

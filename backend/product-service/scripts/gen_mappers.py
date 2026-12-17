#!/usr/bin/env python3
"""Generate MyBatis XML mappers with resultMaps for product-service domain entities."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DOMAIN = ROOT / "src/main/java/com/honorcloudmall/product/domain"
XML_DIR = ROOT / "src/main/resources/mapper"
XML_DIR.mkdir(parents=True, exist_ok=True)


def camel_to_snake(name: str) -> str:
    s1 = re.sub(r"(.)([A-Z][a-z]+)", r"\1_\2", name)
    return re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", s1).lower()


def parse_domain(path: Path):
    text = path.read_text(encoding="utf-8")
    m = re.search(r'@TableName\("([^"]+)"\)', text)
    table = m.group(1) if m else camel_to_snake(path.stem) + "s"
    fields = []
    for line in text.splitlines():
        line = line.strip()
        if line.startswith("private ") and not line.startswith("private static"):
            typ, rest = line[len("private ") :].split(" ", 1)
            field = rest.split(";")[0].strip()
            if field:
                fields.append(field)
    class_name = path.stem
    fqcn = f"com.honorcloudmall.product.domain.{class_name}"
    mapper_ns = f"com.honorcloudmall.product.mapper.{class_name}Mapper"
    rm = f"{class_name}ResultMap"
    lines = [
        '<?xml version="1.0" encoding="UTF-8" ?>',
        '<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"',
        '    "https://mybatis.org/dtd/mybatis-3-mapper.dtd">',
        f'<mapper namespace="{mapper_ns}">',
        "",
        f'  <resultMap id="{rm}" type="{fqcn}">',
    ]
    for f in fields:
        col = camel_to_snake(f)
        tag = "id" if f == "id" else "result"
        lines.append(f'    <{tag} property="{f}" column="{col}"/>')
    lines.append("  </resultMap>")
    lines.append("")
    cols = ", ".join(camel_to_snake(f) for f in fields)
    lines.append("  <sql id=\"Base_Column_List\">")
    lines.append(f"    {cols}")
    lines.append("  </sql>")
    lines.append("")
    lines.append("</mapper>")
    return class_name, table, fields, rm, "\n".join(lines) + "\n"


EXTRA_XML = {}

EXTRA_XML["ProductMapper"] = """
  <sql id="On_Sale_Where">
    status = 1
    AND (audit_status = 'APPROVED' OR audit_status IS NULL)
  </sql>

  <select id="selectIdListByShopId" resultType="long">
    SELECT id FROM products WHERE shop_id = #{shopId}
  </select>

  <select id="countByBrandId" resultType="long">
    SELECT COUNT(1) FROM products WHERE brand_id = #{brandId}
  </select>

  <select id="selectDistinctBrandIdsByShopId" resultType="long">
    SELECT DISTINCT brand_id FROM products
    WHERE shop_id = #{shopId} AND brand_id IS NOT NULL
  </select>

  <select id="selectIdListByShopIdLimited" resultType="long">
    SELECT id FROM products WHERE shop_id = #{shopId} LIMIT #{limit}
  </select>

  <select id="selectByName" resultMap="ProductResultMap">
  if __name__ == "__main__":
    pass
"""